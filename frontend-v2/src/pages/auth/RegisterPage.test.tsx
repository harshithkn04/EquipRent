import {
  act,
  fireEvent,
  render,
  screen,
  within,
} from '@testing-library/react'

import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it, vi } from 'vitest'

import {
  RegisterPage,
  type RegisterPageProps,
} from './RegisterPage'

import App from '../../App'

const validPassword =
  'Correct horse battery staple!'

const passwordPolicyMessage =
  'Password must contain at least 15 characters and must not exceed 72 UTF-8 bytes.'

const fieldLabels = {
  name: 'Full name',
  email: 'Email address',
  phone: 'Mobile number',
  password: 'Password',
  confirmPassword: 'Confirm password',
}

type FieldName = keyof typeof fieldLabels

function renderRegister(
  props: RegisterPageProps = {},
) {
  return render(
    <MemoryRouter>
      <RegisterPage {...props} />
    </MemoryRouter>,
  )
}

function getField(field: FieldName) {
  return screen.getByLabelText(
    new RegExp(`^${fieldLabels[field]}`, 'i'),
    { selector: 'input' },
  )
}

function changeField(
  field: FieldName,
  value: string,
) {
  fireEvent.change(getField(field), {
    target: { value },
  })
}

function fillValidForm() {
  changeField('name', 'Harshith K N')

  changeField(
    'email',
    'harshith@example.test',
  )

  changeField(
    'password',
    validPassword,
  )

  changeField(
    'confirmPassword',
    validPassword,
  )
}

function getSubmitButton() {
  return screen.getByRole('button', {
    name: 'Create account',
  })
}

describe('RegisterPage', () => {
  it('renders all registration fields and sign-in navigation', () => {
    renderRegister()

    expect(
      screen.getByRole('heading', {
        name: 'Create your account',
        level: 1,
      }),
    ).toBeInTheDocument()

    expect(getField('name')).toBeRequired()

    expect(getField('email')).toBeRequired()

    expect(getField('password')).toBeRequired()

    expect(
      getField('confirmPassword'),
    ).toBeRequired()

    expect(
      getField('phone'),
    ).not.toBeRequired()

    expect(
      getField('password'),
    ).toHaveAttribute('type', 'password')

    expect(
      getField('confirmPassword'),
    ).toHaveAttribute('type', 'password')

    expect(
      getSubmitButton(),
    ).toBeInTheDocument()

    expect(
      screen.getByRole('link', {
        name: 'Sign in',
      }),
    ).toHaveAttribute('href', '/login')
  })

  it('validates required registration fields', async () => {
    const user = userEvent.setup()
    const onRegister = vi.fn()

    renderRegister({ onRegister })

    await user.click(getSubmitButton())

    expect(
      screen.getByText('Name is required.'),
    ).toBeInTheDocument()

    expect(
      screen.getByText('Email is required.'),
    ).toBeInTheDocument()

    expect(
      screen.getByText('Password is required.'),
    ).toBeInTheDocument()

    expect(
      screen.getByText('Confirm your password.'),
    ).toBeInTheDocument()

    expect(onRegister).not.toHaveBeenCalled()
  })

  it.each([
    [
      'name',
      'a'.repeat(101),
      'Name must not exceed 100 characters.',
    ],
    [
      'email',
      'invalid-email',
      'Enter a valid email address.',
    ],
    [
      'email',
      `${'a'.repeat(256)}@example.test`,
      'Email must not exceed 255 characters.',
    ],
    [
      'password',
      'Short-password',
      passwordPolicyMessage,
    ],
    [
      'password',
      'é'.repeat(37),
      passwordPolicyMessage,
    ],
    [
      'phone',
      '12345',
      'Enter a valid international phone number.',
    ],
  ] as const)(
    'rejects invalid %s values',
    async (field, value, message) => {
      const user = userEvent.setup()
      const onRegister = vi.fn()

      renderRegister({ onRegister })

      fillValidForm()
      changeField(field, value)

      if (field === 'password') {
        changeField(
          'confirmPassword',
          value,
        )
      }

      await user.click(getSubmitButton())

      expect(
        screen.getByText(message),
      ).toBeInTheDocument()

      expect(
        onRegister,
      ).not.toHaveBeenCalled()
    },
  )

  it('rejects mismatched passwords', async () => {
    const user = userEvent.setup()
    const onRegister = vi.fn()

    renderRegister({ onRegister })

    fillValidForm()

    changeField(
      'confirmPassword',
      'Different-password-123',
    )

    await user.click(getSubmitButton())

    expect(
      screen.getByText(
        'Passwords do not match.',
      ),
    ).toBeInTheDocument()

    expect(
      onRegister,
    ).not.toHaveBeenCalled()
  })

  it('submits registration without optional phone or confirmation fields', async () => {
    const user = userEvent.setup()

    const onRegister = vi
      .fn()
      .mockResolvedValue(undefined)

    renderRegister({ onRegister })

    fillValidForm()

    await user.click(getSubmitButton())

    expect(
      onRegister,
    ).toHaveBeenCalledOnce()

    expect(onRegister).toHaveBeenCalledWith({
      name: 'Harshith K N',
      email: 'harshith@example.test',
      password: validPassword,
    })
  })

  it('includes a valid international phone number when provided', async () => {
    const user = userEvent.setup()

    const onRegister = vi
      .fn()
      .mockResolvedValue(undefined)

    renderRegister({ onRegister })

    fillValidForm()

    changeField('phone', '+12025550123')

    await user.click(getSubmitButton())

    expect(onRegister).toHaveBeenCalledWith({
      name: 'Harshith K N',
      email: 'harshith@example.test',
      password: validPassword,
      phone: '+12025550123',
    })
  })

  it('prevents duplicate submissions and displays registration success', async () => {
    const user = userEvent.setup()

    let finishRegistration!: () => void

    const onRegister = vi.fn(
      () =>
        new Promise<void>((resolve) => {
          finishRegistration = resolve
        }),
    )

    renderRegister({ onRegister })

    fillValidForm()

    const submitButton = getSubmitButton()

    await user.click(submitButton)

    expect(submitButton).toBeDisabled()

    expect(submitButton).toHaveAttribute(
      'aria-busy',
      'true',
    )

    await user.click(submitButton)

    expect(
      onRegister,
    ).toHaveBeenCalledOnce()

    await act(async () => {
      finishRegistration()
    })

    expect(
      screen.getByText(
        'Account created. Sign in to continue.',
      ),
    ).toBeInTheDocument()
  })

  it('displays a safe registration error', async () => {
    const user = userEvent.setup()

    const onRegister = vi
      .fn()
      .mockRejectedValue(
        new Error('Internal database details'),
      )

    renderRegister({ onRegister })

    fillValidForm()

    await user.click(getSubmitButton())

    expect(
      await screen.findByText(
        'Unable to create your account. Please try again.',
      ),
    ).toBeInTheDocument()

    expect(
      screen.queryByText(
        'Internal database details',
      ),
    ).not.toBeInTheDocument()
  })

  it('updates password requirements as the user enters a password', () => {
    renderRegister()

    const requirements = screen.getByRole(
      'list',
      {
        name: 'Password requirements',
      },
    )

    const lengthRequirement = within(
      requirements,
    )
      .getByText('At least 15 characters')
      .closest('li')

    expect(
      lengthRequirement,
    ).toHaveTextContent('Not met')

    changeField('password', validPassword)

    expect(
      lengthRequirement,
    ).toHaveTextContent('Requirement met')

    expect(
      within(requirements).getByText(
        'No more than 72 UTF-8 bytes',
      ),
    ).toBeInTheDocument()
  })

  it('supports the Google authentication callback', async () => {
    const user = userEvent.setup()
    const onGoogleSignIn = vi.fn()

    renderRegister({ onGoogleSignIn })

    await user.click(
      screen.getByRole('button', {
        name: 'Continue with Google',
      }),
    )

    expect(
      onGoogleSignIn,
    ).toHaveBeenCalledOnce()
  })

  it('renders the registration form through the application router', () => {
    render(
      <MemoryRouter
        initialEntries={['/register']}
      >
        <App />
      </MemoryRouter>,
    )

    expect(
      getField('name'),
    ).toBeInTheDocument()

    expect(
      getSubmitButton(),
    ).toBeInTheDocument()
  })
})