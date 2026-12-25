import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it, vi } from 'vitest'
import { Navbar } from './Navbar'

const demoUser = {
  name: 'Harshith K N',
}

function renderNavbar() {
  return render(
    <MemoryRouter>
      <Navbar />
    </MemoryRouter>,
  )
}

function renderAuthenticatedNavbar(
  mode: 'rent' | 'host' = 'rent',
) {
  const onModeChange = vi.fn()
  const onLogout = vi.fn()

  render(
    <MemoryRouter>
      <Navbar
        user={demoUser}
        mode={mode}
        onModeChange={onModeChange}
        onLogout={onLogout}
      />
    </MemoryRouter>,
  )

  return {
    onModeChange,
    onLogout,
  }
}

describe('Navbar component', () => {
  it('provides a brand link to the homepage', () => {
    renderNavbar()

    expect(
      screen.getByRole('link', {
        name: 'EquipRent',
      }),
    ).toHaveAttribute('href', '/')
  })

  it('provides marketplace navigation links', () => {
    renderNavbar()

    const navigation = screen.getByRole('navigation', {
      name: 'Main navigation',
    })

    expect(
      within(navigation).getByRole('link', {
        name: 'Browse equipment',
      }),
    ).toHaveAttribute('href', '/equipment')

    expect(
      within(navigation).getByRole('link', {
        name: 'How it works',
      }),
    ).toHaveAttribute('href', '/how-it-works')
  })

  it('provides authentication and listing links for guests', () => {
    renderNavbar()

    const navigation = screen.getByRole('navigation', {
      name: 'Main navigation',
    })

    expect(
      within(navigation).getByRole('link', {
        name: 'Sign in',
      }),
    ).toHaveAttribute('href', '/login')

    expect(
      within(navigation).getByRole('link', {
        name: 'Register',
      }),
    ).toHaveAttribute('href', '/register')

    expect(
      within(navigation).getByRole('link', {
        name: 'List equipment',
      }),
    ).toHaveAttribute('href', '/list-equipment')

    expect(
      within(navigation).queryByRole('button', {
        name: 'Rent',
      }),
    ).not.toBeInTheDocument()

    expect(
      screen.queryByRole('button', {
        name: 'Account menu',
      }),
    ).not.toBeInTheDocument()
  })

  it('opens and closes the mobile navigation menu', async () => {
    const user = userEvent.setup()

    renderNavbar()

    const menuButton = screen.getByRole('button', {
      name: 'Open menu',
    })

    expect(menuButton).toHaveAttribute(
      'aria-expanded',
      'false',
    )

    await user.click(menuButton)

    expect(
      screen.getByRole('navigation', {
        name: 'Mobile navigation',
      }),
    ).toBeInTheDocument()

    const closeButton = screen.getByRole('button', {
      name: 'Close menu',
    })

    expect(closeButton).toHaveAttribute(
      'aria-expanded',
      'true',
    )

    await user.click(closeButton)

    expect(
      screen.queryByRole('navigation', {
        name: 'Mobile navigation',
      }),
    ).not.toBeInTheDocument()
  })

  it('displays authenticated navigation without guest links', () => {
    renderAuthenticatedNavbar()

    const navigation = screen.getByRole('navigation', {
      name: 'Main navigation',
    })

    expect(
      screen.queryByRole('link', {
        name: 'Sign in',
      }),
    ).not.toBeInTheDocument()

    expect(
      screen.queryByRole('link', {
        name: 'Log in',
      }),
    ).not.toBeInTheDocument()

    expect(
      screen.queryByRole('link', {
        name: 'Register',
      }),
    ).not.toBeInTheDocument()

    expect(
      screen.queryByRole('link', {
        name: 'Sign up',
      }),
    ).not.toBeInTheDocument()

    expect(
      within(navigation).getByRole('link', {
        name: 'Messages',
      }),
    ).toHaveAttribute('href', '/messages')

    expect(
      within(navigation).getByRole('link', {
        name: 'Notifications',
      }),
    ).toHaveAttribute('href', '/notifications')

    expect(
      screen.getByRole('button', {
        name: 'Account menu',
      }),
    ).toBeInTheDocument()
  })

  it('supports switching between Rent and Host modes', async () => {
    const user = userEvent.setup()

    const { onModeChange } = renderAuthenticatedNavbar()

    const navigation = screen.getByRole('navigation', {
      name: 'Main navigation',
    })

    const rentButton = within(navigation).getByRole(
      'button',
      { name: 'Rent' },
    )

    const hostButton = within(navigation).getByRole(
      'button',
      { name: 'Host' },
    )

    expect(rentButton).toHaveAttribute(
      'aria-pressed',
      'true',
    )

    expect(hostButton).toHaveAttribute(
      'aria-pressed',
      'false',
    )

    await user.click(hostButton)

    expect(onModeChange).toHaveBeenCalledWith('host')
  })

  it('provides a single account menu with profile and logout actions', async () => {
    const user = userEvent.setup()

    const { onLogout } = renderAuthenticatedNavbar()

    expect(
      screen.getAllByRole('button', {
        name: 'Account menu',
      }),
    ).toHaveLength(1)

    const accountButton = screen.getByRole('button', {
      name: 'Account menu',
    })

    expect(accountButton).toHaveAttribute(
      'aria-expanded',
      'false',
    )

    await user.click(accountButton)

    expect(accountButton).toHaveAttribute(
      'aria-expanded',
      'true',
    )

    const accountNavigation = screen.getByRole(
      'navigation',
      { name: 'Account navigation' },
    )

    expect(
      within(accountNavigation).getByRole('link', {
        name: 'My profile',
      }),
    ).toHaveAttribute('href', '/profile')

    expect(
      within(accountNavigation).getByRole('link', {
        name: 'Account settings',
      }),
    ).toHaveAttribute('href', '/settings')

    await user.click(
      within(accountNavigation).getByRole('button', {
        name: 'Logout',
      }),
    )

    expect(onLogout).toHaveBeenCalledOnce()
  })

  it('displays authentication links in the guest mobile menu', async () => {
    const user = userEvent.setup()

    renderNavbar()

    await user.click(
      screen.getByRole('button', {
        name: 'Open menu',
      }),
    )

    const navigation = screen.getByRole('navigation', {
      name: 'Mobile navigation',
    })

    expect(
      within(navigation).getByRole('link', {
        name: 'Sign in',
      }),
    ).toBeInTheDocument()

    expect(
      within(navigation).getByRole('link', {
        name: 'Register',
      }),
    ).toBeInTheDocument()
  })

  it('displays Host mode without duplicate account controls in the authenticated mobile menu', async () => {
    const user = userEvent.setup()

    const { onModeChange } =
      renderAuthenticatedNavbar('host')

    await user.click(
      screen.getByRole('button', {
        name: 'Open menu',
      }),
    )

    const navigation = screen.getByRole('navigation', {
      name: 'Mobile navigation',
    })

    expect(
      within(navigation).getByRole('button', {
        name: 'Host',
      }),
    ).toHaveAttribute('aria-pressed', 'true')

    expect(
      within(navigation).queryByRole('link', {
        name: 'Sign in',
      }),
    ).not.toBeInTheDocument()

    expect(
      within(navigation).queryByRole('link', {
        name: 'Register',
      }),
    ).not.toBeInTheDocument()

    expect(
      screen.getAllByRole('button', {
        name: 'Account menu',
      }),
    ).toHaveLength(1)

    await user.click(
      within(navigation).getByRole('button', {
        name: 'Rent',
      }),
    )

    expect(onModeChange).toHaveBeenCalledWith('rent')
  })
})