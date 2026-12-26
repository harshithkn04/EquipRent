import { Outlet } from 'react-router'
import { Navbar } from './Navbar'
import { Footer } from './Footer'

export function AppLayout() {
  return (
    <div className="flex min-h-screen flex-col bg-slate-50">

      <a
        href="#main-content"
        className="
          sr-only focus:not-sr-only
          focus:fixed focus:left-4 focus:top-4
          focus:z-[100] focus:rounded-lg
          focus:bg-brand-700 focus:px-5
          focus:py-3 focus:text-white
        "
      >
        Skip to content
      </a>

      <Navbar />

      <main
        id="main-content"
        tabIndex={-1}
        className="flex-1"
      >
        <Outlet />
      </main>

      <Footer />

    </div>
  )
}