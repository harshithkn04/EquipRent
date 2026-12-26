import {
  render,
  screen,
  within,
} from '@testing-library/react'

import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import { Footer } from './Footer'
import App from '../../App'

function renderFooter() {
  return render(
    <MemoryRouter>
      <Footer />
    </MemoryRouter>,
  )
}

describe('Footer component', () => {
  it('renders the footer landmark and EquipRent branding', () => {
    renderFooter()

    const footer = screen.getByRole('contentinfo')

    expect(
      within(footer).getByText('EquipRent'),
    ).toBeInTheDocument()

    expect(
      within(footer).getByText(
        'Rent what you need. Share what you own.',
      ),
    ).toBeInTheDocument()
  })

  it('provides marketplace and hosting navigation links', () => {
    renderFooter()

    const navigation = screen.getByRole(
      'navigation',
      {
        name: 'Footer navigation',
      },
    )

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

    expect(
      within(navigation).getByRole('link', {
        name: 'Become a host',
      }),
    ).toHaveAttribute('href', '/list-equipment')
  })

  it('avoids redundant authentication and account links', () => {
    renderFooter()

    const footer = screen.getByRole('contentinfo')

    expect(
      within(footer).queryByRole('link', {
        name: /sign in|register|account|log in|sign up/i,
      }),
    ).not.toBeInTheDocument()

    expect(
      within(footer).queryByRole('button', {
        name: /sign in|register|account|logout/i,
      }),
    ).not.toBeInTheDocument()
  })

  it('displays copyright with the current year', () => {
    renderFooter()

    const currentYear = new Date().getFullYear()

    expect(
      screen.getByText(
        `© ${currentYear} EquipRent`,
      ),
    ).toBeInTheDocument()
  })

  it('integrates with the shared layout and supports navigation', async () => {
    const user = userEvent.setup()

    render(
      <MemoryRouter
        initialEntries={['/equipment']}
      >
        <App />
      </MemoryRouter>,
    )

    const footer = screen.getByRole('contentinfo')

    expect(footer).toBeInTheDocument()

    await user.click(
      within(footer).getByRole('link', {
        name: 'How it works',
      }),
    )

    expect(
      screen.getByRole('heading', {
        name: 'How it works',
        level: 1,
      }),
    ).toBeInTheDocument()

    expect(
      screen.getByRole('contentinfo'),
    ).toBeInTheDocument()
  })
})