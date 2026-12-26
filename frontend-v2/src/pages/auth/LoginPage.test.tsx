import {
  act,
  fireEvent,
  render,
  screen,
} from '@testing-library/react'

import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it, vi } from 'vitest'

import {
  LoginPage,
  type LoginPageProps,
} from './LoginPage'

import App from '../../App'

function renderLogin(
  props: LoginPageProps = {},
) {
  return render(
    <MemoryRouter>
      <LoginPage {...props} />
    </MemoryRouter>,
  )
}

async function fillCredentials(
  user: ReturnType<typeof userEvent.setup>,
) {
  await user.type(
    screen.getByRole('textbox', {
      name: /email address/i,
    }),
    'harshith@example.test',
  )

  await user.type(
    screen.getByLabelText(/^password/i, {
      selector: 'input',
    }),
    'Demo-password-123',
  )
}

describe('LoginPage', () => {
  it('renders the sign-in form and navigation links', () => {
    renderLogin()

    expect(
      screen.getByRole('heading', {
        name: 'Sign in',
        level: 1,
      }),
    ).toBeInTheDocument()

    expect(
      screen.getByRole('textbox', {
        name: /email address/i,
      }),
    ).toBeInTheDocument()

    expect(
      screen.getByLabelText(/^password/i, {
        selector: 'input',
      }),
    ).toHaveAttribute('type', 'password')

    expect(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    ).toBeInTheDocument()

    expect(
      screen.getByRole('link', {
        name: 'Forgot password?',
      }),
    ).toHaveAttribute(
      'href',
      '/forgot-password',
    )

    expect(
      screen.getByRole('link', {
        name: 'Create an account',
      }),
    ).toHaveAttribute('href', '/register')
  })

  it('validates required email and password fields', async () => {
    const user = userEvent.setup()
    const onSignIn = vi.fn()

    renderLogin({ onSignIn })

    await user.click(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    )

    expect(
      screen.getByText('Email is required.'),
    ).toBeInTheDocument()

    expect(
      screen.getByText('Password is required.'),
    ).toBeInTheDocument()

    expect(onSignIn).not.toHaveBeenCalled()
  })

  it('rejects an invalid email address', async () => {
    const user = userEvent.setup()
    const onSignIn = vi.fn()

    renderLogin({ onSignIn })

    await user.type(
      screen.getByRole('textbox', {
        name: /email address/i,
      }),
      'invalid-email',
    )

    await user.type(
      screen.getByLabelText(/^password/i, {
        selector: 'input',
      }),
      'Demo-password-123',
    )

    await user.click(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    )

    expect(
      screen.getByText(
        'Enter a valid email address.',
      ),
    ).toBeInTheDocument()

    expect(onSignIn).not.toHaveBeenCalled()
  })

  it('rejects emails exceeding the maximum length', async () => {
    const user = userEvent.setup()
    const onSignIn = vi.fn()

    renderLogin({ onSignIn })

    fireEvent.change(
      screen.getByRole('textbox', {
        name: /email address/i,
      }),
      {
        target: {
          value: `${'a'.repeat(256)}@example.test`,
        },
      },
    )

    await user.type(
      screen.getByLabelText(/^password/i, {
        selector: 'input',
      }),
      'Demo-password-123',
    )

    await user.click(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    )

    expect(
      screen.getByText(
        'Email must not exceed 255 characters.',
      ),
    ).toBeInTheDocument()

    expect(onSignIn).not.toHaveBeenCalled()
  })

  it('rejects passwords exceeding the BCrypt byte limit', async () => {
    const user = userEvent.setup()
    const onSignIn = vi.fn()

    renderLogin({ onSignIn })

    await fillCredentials(user)

    fireEvent.change(
      screen.getByLabelText(/^password/i, {
        selector: 'input',
      }),
      {
        target: {
          value: 'Ã©'.repeat(37),
        },
      },
    )

    await user.click(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    )

    expect(
      screen.getByText(
        'Password must not exceed 72 UTF-8 bytes.',
      ),
    ).toBeInTheDocument()

    expect(onSignIn).not.toHaveBeenCalled()
  })

  it('submits valid credentials to the authentication callback', async () => {
    const user = userEvent.setup()

    const onSignIn = vi
      .fn()
      .mockResolvedValue(undefined)

    renderLogin({ onSignIn })

    await fillCredentials(user)

    await user.click(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    )

    expect(onSignIn).toHaveBeenCalledOnce()

    expect(onSignIn).toHaveBeenCalledWith({
      email: 'harshith@example.test',
      password: 'Demo-password-123',
    })
  })

  it('disables submission while authentication is pending', async () => {
    const user = userEvent.setup()

    let finishSignIn!: () => void

    const onSignIn = vi.fn(
      () =>
        new Promise<void>((resolve) => {
          finishSignIn = resolve
        }),
    )

    renderLogin({ onSignIn })

    await fillCredentials(user)

    const submitButton = screen.getByRole(
      'button',
      { name: 'Sign in' },
    )

    await user.click(submitButton)

    expect(submitButton).toBeDisabled()

    expect(submitButton).toHaveAttribute(
      'aria-busy',
      'true',
    )

    await act(async () => {
      finishSignIn()
    })

    expect(submitButton).toBeEnabled()
  })

  it('displays a safe authentication error', async () => {
    const user = userEvent.setup()

    const onSignIn = vi
      .fn()
      .mockRejectedValue(
        new Error('Internal authentication details'),
      )

    renderLogin({ onSignIn })

    await fillCredentials(user)

    await user.click(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    )

    expect(
      await screen.findByText(
        'Unable to sign in. Please check your credentials and try again.',
      ),
    ).toBeInTheDocument()

    expect(
      screen.queryByText(
        'Internal authentication details',
      ),
    ).not.toBeInTheDocument()
  })

  it('allows users to toggle password visibility', async () => {
    const user = userEvent.setup()

    renderLogin()

    const password = screen.getByLabelText(
      /^password/i,
      { selector: 'input' },
    )

    expect(password).toHaveAttribute(
      'type',
      'password',
    )

    await user.click(
      screen.getByRole('button', {
        name: 'Show password',
      }),
    )

    expect(password).toHaveAttribute(
      'type',
      'text',
    )

    await user.click(
      screen.getByRole('button', {
        name: 'Hide password',
      }),
    )

    expect(password).toHaveAttribute(
      'type',
      'password',
    )
  })

  it('supports the Google sign-in callback', async () => {
    const user = userEvent.setup()
    const onGoogleSignIn = vi.fn()

    renderLogin({ onGoogleSignIn })

    await user.click(
      screen.getByRole('button', {
        name: 'Continue with Google',
      }),
    )

    expect(
      onGoogleSignIn,
    ).toHaveBeenCalledOnce()
  })

  it('renders the complete login form through the application router', () => {
    render(
      <MemoryRouter
        initialEntries={['/login']}
      >
        <App />
      </MemoryRouter>,
    )

    expect(
      screen.getByRole('textbox', {
        name: /email address/i,
      }),
    ).toBeInTheDocument()

    expect(
      screen.getByRole('button', {
        name: 'Sign in',
      }),
    ).toBeInTheDocument()
  })
})