import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { Input } from './Input'

describe('Input component', () => {
  it('renders an accessible labelled input', () => {
    render(<Input label="Email address" type="email" />)

    expect(
      screen.getByLabelText('Email address'),
    ).toBeInTheDocument()
  })

  it('allows the user to enter text', async () => {
    const user = userEvent.setup()

    render(<Input label="Full name" />)

    const input = screen.getByLabelText('Full name')

    await user.type(input, 'Harshith')

    expect(input).toHaveValue('Harshith')
  })

  it('supports the disabled state', () => {
    render(<Input label="Email address" disabled />)

    expect(
      screen.getByLabelText('Email address'),
    ).toBeDisabled()
  })

  it('displays an accessible validation error', () => {
    render(
      <Input
        label="Email address"
        error="Enter a valid email address."
      />,
    )

    const input = screen.getByLabelText('Email address')

    expect(input).toHaveAttribute('aria-invalid', 'true')

    expect(input).toHaveAccessibleDescription(
      'Enter a valid email address.',
    )
  })

  it('displays accessible helper text', () => {
    render(
      <Input
        label="Password"
        type="password"
        helperText="Use at least 15 characters."
      />,
    )

    expect(
      screen.getByLabelText('Password'),
    ).toHaveAccessibleDescription(
      'Use at least 15 characters.',
    )
  })

  it('toggles password visibility', async () => {
    const user = userEvent.setup()

    render(<Input label="Password" type="password" />)

    const input = screen.getByLabelText('Password')

    expect(input).toHaveAttribute('type', 'password')

    await user.click(
      screen.getByRole('button', {
        name: 'Show password',
      }),
    )

    expect(input).toHaveAttribute('type', 'text')

    await user.click(
      screen.getByRole('button', {
        name: 'Hide password',
      }),
    )

    expect(input).toHaveAttribute('type', 'password')
  })
})