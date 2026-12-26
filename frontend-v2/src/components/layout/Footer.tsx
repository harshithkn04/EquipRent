import { Link } from 'react-router'
import { Package } from 'lucide-react'

const footerGroups = [
  {
    title: 'Explore',
    links: [
      {
        label: 'Browse equipment',
        path: '/equipment',
      },
      {
        label: 'How it works',
        path: '/how-it-works',
      },
    ],
  },
  {
    title: 'Hosting',
    links: [
      {
        label: 'Become a host',
        path: '/list-equipment',
      },
    ],
  },
]

export function Footer() {
  const currentYear = new Date().getFullYear()

  return (
    <footer
      className="
        bg-brand-950 text-white
      "
    >
      <div
        className="
          mx-auto max-w-7xl
          px-4 sm:px-6 lg:px-8
        "
      >
        <div
          className="
            grid gap-10 py-12
            md:grid-cols-2 lg:gap-16
          "
        >

          {/* Brand identity */}

          <div>
            <div
              className="
                flex items-center gap-3
              "
            >
              <div
                className="
                  flex h-11 w-11
                  items-center justify-center
                  rounded-xl bg-white/10
                  text-brand-100
                "
              >
                <Package
                  size={25}
                  aria-hidden="true"
                />
              </div>

              <span
                className="
                  text-2xl font-bold
                  tracking-tight text-white
                "
              >
                EquipRent
              </span>
            </div>

            <p
              className="
                mt-5 max-w-sm
                text-sm leading-relaxed
                text-white/80
              "
            >
              Rent what you need. Share what you own.
            </p>
          </div>

          {/* Footer navigation */}

          <nav
            aria-label="Footer navigation"
            className="
              grid grid-cols-2
              gap-8 sm:gap-12
            "
          >
            {footerGroups.map((group) => (
              <div key={group.title}>
                <h2
                  className="
                    text-sm font-semibold
                    text-white
                  "
                >
                  {group.title}
                </h2>

                <ul className="mt-5 space-y-4">
                  {group.links.map((link) => (
                    <li key={link.path}>
                      <Link
                        to={link.path}
                        className="
                          rounded-md text-sm
                          leading-relaxed text-white/80
                          transition-colors
                          hover:text-white
                          hover:underline
                          focus-visible:outline-none
                          focus-visible:ring-2
                          focus-visible:ring-brand-100
                          focus-visible:ring-offset-4
                          focus-visible:ring-offset-brand-950
                        "
                      >
                        {link.label}
                      </Link>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </nav>
        </div>

        {/* Copyright */}

        <div
          className="
            border-t border-white/15
            py-6 text-center
            sm:text-left
          "
        >
          <p className="text-sm text-white/70">
            © {currentYear} EquipRent
          </p>
        </div>
      </div>
    </footer>
  )
}