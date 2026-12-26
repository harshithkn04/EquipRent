import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import App from './App'

function renderApplication(path = '/') {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>,
  )
}

describe('EquipRent application routing', () => {
  it('renders the homepage with the brand and shared navigation', () => {
    renderApplication()

    expect(
      screen.getByRole('link', {
        name: 'EquipRent',
      }),
    ).toHaveAttribute('href', '/')

    expect(
      screen.getByRole('heading', {
        name: 'Own less. Experience more.',
        level: 1,
      }),
    ).toBeInTheDocument()

    expect(
      screen.getByRole('navigation', {
        name: 'Main navigation',
      }),
    ).toBeInTheDocument()

    expect(
      screen.getAllByRole('main'),
    ).toHaveLength(1)
  })

  it.each([
    ['/equipment', 'Browse equipment'],
    ['/how-it-works', 'How it works'],
    ['/login', 'Sign in'],
    ['/register', 'Create your account'],
    ['/list-equipment', 'List equipment'],
  ])(
    'renders the correct page for %s',
    (path, heading) => {
      renderApplication(path)

      const main = screen.getByRole('main')

      expect(
        within(main).getByRole('heading', {
          name: heading,
          level: 1,
        }),
      ).toBeInTheDocument()

      expect(
        screen.getByRole('navigation', {
          name: 'Main navigation',
        }),
      ).toBeInTheDocument()
    },
  )

  it('navigates between pages using the shared Navbar', async () => {
    const user = userEvent.setup()

    renderApplication()

    const navigation = screen.getByRole(
      'navigation',
      { name: 'Main navigation' },
    )

    await user.click(
      within(navigation).getByRole('link', {
        name: 'Browse equipment',
      }),
    )

    expect(
      screen.getByRole('heading', {
        name: 'Browse equipment',
        level: 1,
      }),
    ).toBeInTheDocument()

    await user.click(
      screen.getByRole('link', {
        name: 'EquipRent',
      }),
    )

    expect(
      screen.getByRole('heading', {
        name: 'Own less. Experience more.',
        level: 1,
      }),
    ).toBeInTheDocument()
  })

  it('renders a custom 404 page and allows returning home', async () => {
    const user = userEvent.setup()

    renderApplication('/unknown-page')

    expect(
      screen.getByRole('heading', {
        name: 'Page not found',
        level: 1,
      }),
    ).toBeInTheDocument()

    await user.click(
      screen.getByRole('link', {
        name: 'Back to home',
      }),
    )

    expect(
      screen.getByRole('heading', {
        name: 'Own less. Experience more.',
        level: 1,
      }),
    ).toBeInTheDocument()
  })
})