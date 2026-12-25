import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { Button } from './Button'

describe('Button component', () => {
  it('renders the button label', () => {
    render(<Button>Explore equipment</Button>)

    expect(
      screen.getByRole('button', {
        name: 'Explore equipment',
      }),
    ).toBeInTheDocument()
  })

  it('defaults to a non-submit button', () => {
    render(<Button>Continue</Button>)

    expect(
      screen.getByRole('button'),
    ).toHaveAttribute('type', 'button')
  })

  it('supports an explicit submit type', () => {
    render(<Button type="submit">Register</Button>)

    expect(
      screen.getByRole('button'),
    ).toHaveAttribute('type', 'submit')
  })
    it('disables the button while loading', async () => {
    const user = userEvent.setup()
    const onClick = vi.fn()

    render(
      <Button isLoading onClick={onClick}>
        Book now
      </Button>,
    )

    const button = screen.getByRole('button')

    expect(button).toBeDisabled()

    await user.click(button)

    expect(onClick).not.toHaveBeenCalled()
  })

  it('communicates the loading state accessibly', () => {
    render(<Button isLoading>Processing</Button>)

    expect(
      screen.getByRole('button'),
    ).toHaveAttribute('aria-busy', 'true')
  })

  it('calls the click handler', async () => {
    const user = userEvent.setup()
    const onClick = vi.fn()

    render(<Button onClick={onClick}>Book now</Button>)

    await user.click(screen.getByRole('button'))

    expect(onClick).toHaveBeenCalledTimes(1)
  })

  it('prevents interactions when disabled', async () => {
    const user = userEvent.setup()
    const onClick = vi.fn()

    render(
      <Button disabled onClick={onClick}>
        Unavailable
      </Button>,
    )

    const button = screen.getByRole('button')

    expect(button).toBeDisabled()

    await user.click(button)

    expect(onClick).not.toHaveBeenCalled()
  })
})