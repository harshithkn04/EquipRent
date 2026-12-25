import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App'

describe('EquipRent application', () => {
  it('renders the EquipRent brand heading', () => {
    render(<App />)

    expect(
      screen.getByRole('heading', {
        name: 'EquipRent',
        level: 1,
      }),
    ).toBeInTheDocument()
  })
})