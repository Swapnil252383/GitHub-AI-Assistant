import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../context/AuthContext'
import LandingPage from '../pages/LandingPage'

vi.mock('../api/axios', () => ({
  default: { defaults: { baseURL: 'http://localhost:8080' }, get: vi.fn().mockRejectedValue({ response: { status: 401 } }) },
  initializeCsrf: vi.fn().mockResolvedValue(undefined)
}))

describe('LandingPage', () => {
  it('renders the project headline and GitHub login action', async () => {
    render(<MemoryRouter><AuthProvider><LandingPage /></AuthProvider></MemoryRouter>)
    expect(screen.getByText(/Understand your codebase/i)).toBeInTheDocument()
    expect(await screen.findByRole('button', { name: /Continue with GitHub/i })).toBeInTheDocument()
  })
})
