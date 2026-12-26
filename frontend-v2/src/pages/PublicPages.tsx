import type { ReactNode } from 'react'
import { Link } from 'react-router'

import {
  ArrowRight,
  Search,
  CalendarDays,
  Package,
  Compass,
} from 'lucide-react'

const primaryLinkClass = `
  inline-flex items-center justify-center
  gap-2 rounded-xl bg-brand-700
  px-6 py-3 text-sm font-semibold
  text-white shadow-sm
  transition-all hover:bg-brand-800
  motion-safe:hover:-translate-y-0.5
  focus-visible:outline-none
  focus-visible:ring-2
  focus-visible:ring-brand-500
  focus-visible:ring-offset-2
`

interface PageIntroProps {
  title: string
  description: string
  children?: ReactNode
}

function PageIntro({
  title,
  description,
  children,
}: PageIntroProps) {
  return (
    <section
      className="
        mx-auto max-w-7xl
        px-4 py-12 sm:px-6
        sm:py-16 lg:px-8
      "
    >
      <h1
        className="
          text-3xl font-bold
          tracking-tight text-brand-950
          sm:text-4xl
        "
      >
        {title}
      </h1>

      <p
        className="
          mt-4 max-w-2xl
          text-base leading-relaxed
          text-muted
        "
      >
        {description}
      </p>

      {children && (
        <div className="mt-8">
          {children}
        </div>
      )}
    </section>
  )
}

/* Homepage */

export function HomePage() {
  return (
    <section
      className="
        mx-auto max-w-7xl
        px-4 py-10 sm:px-6
        sm:py-16 lg:px-8
      "
    >
      <div
        className="
          overflow-hidden rounded-3xl
          border border-brand-100
          bg-gradient-to-br from-brand-50
          via-white to-brand-100
          px-6 py-16 sm:px-12
          sm:py-24
        "
      >
        <div className="max-w-2xl">

          <h1
            className="
              text-4xl font-bold
              leading-tight tracking-tight
              text-brand-950 sm:text-6xl
            "
          >
            Own less. Experience more.
          </h1>

          <p
            className="
              mt-6 max-w-xl
              text-lg leading-relaxed
              text-muted
            "
          >
            Rent what you need. Share what you own.
            Discover equipment for your next
            adventure, project or passion.
          </p>

          <div
            className="
              mt-8 flex flex-wrap
              items-center gap-4
            "
          >
            <Link
              to="/equipment"
              className={primaryLinkClass}
            >
              Explore equipment

              <ArrowRight
                size={18}
                aria-hidden="true"
              />
            </Link>

            <Link
              to="/list-equipment"
              className="
                inline-flex items-center
                justify-center rounded-xl
                border border-brand-700
                bg-white px-6 py-3
                text-sm font-semibold
                text-brand-800
                transition-colors
                hover:bg-brand-50
              "
            >
              Become a host
            </Link>
          </div>

        </div>
      </div>
    </section>
  )
}

/* Equipment marketplace */

export function EquipmentPage() {
  return (
    <PageIntro
      title="Browse equipment"
      description="
        Find the right equipment for your next
        project, adventure or everyday need.
      "
    >
      <div
        className="
          rounded-2xl border border-border
          bg-white p-8 text-center
        "
      >
        <Search
          size={36}
          className="mx-auto text-brand-700"
          aria-hidden="true"
        />

        <p className="mt-4 text-muted">
          The equipment catalogue is coming soon.
        </p>
      </div>
    </PageIntro>
  )
}

/* How it works */

export function HowItWorksPage() {
  const steps = [
    {
      icon: Search,
      title: 'Find your equipment',
      description:
        'Explore equipment and choose what suits your needs.',
    },
    {
      icon: CalendarDays,
      title: 'Request a rental',
      description:
        'Select rental dates and submit a booking request.',
    },
    {
      icon: Package,
      title: 'Collect and return',
      description:
        'Coordinate with the host, use the equipment and return it.',
    },
  ]

  return (
    <PageIntro
      title="How it works"
      description="
        Renting equipment should be simple,
        convenient and accessible.
      "
    >
      <div
        className="
          grid gap-5 sm:grid-cols-3
        "
      >
        {steps.map((step) => {
          const Icon = step.icon

          return (
            <div
              key={step.title}
              className="
                rounded-2xl border border-border
                bg-white p-6 shadow-sm
              "
            >
              <div
                className="
                  flex h-12 w-12
                  items-center justify-center
                  rounded-xl bg-brand-50
                  text-brand-700
                "
              >
                <Icon
                  size={25}
                  aria-hidden="true"
                />
              </div>

              <h2
                className="
                  mt-5 text-lg font-semibold
                  text-brand-950
                "
              >
                {step.title}
              </h2>

              <p
                className="
                  mt-2 text-sm leading-relaxed
                  text-muted
                "
              >
                {step.description}
              </p>
            </div>
          )
        })}
      </div>
    </PageIntro>
  )
}

/* Authentication page foundations */

export function LoginPage() {
  return (
    <PageIntro
      title="Sign in"
      description="Good to see you again!"
    >
      <p className="text-muted">
        New to EquipRent?{' '}

        <Link
          to="/register"
          className="
            font-semibold text-brand-700
            hover:underline
          "
        >
          Create an account
        </Link>
      </p>
    </PageIntro>
  )
}

export function RegisterPage() {
  return (
    <PageIntro
      title="Create your account"
      description="
        Unlock a world of rental possibilities.
        One account to rent and host.
      "
    >
      <p className="text-muted">
        Already have an account?{' '}

        <Link
          to="/login"
          className="
            font-semibold text-brand-700
            hover:underline
          "
        >
          Sign in
        </Link>
      </p>
    </PageIntro>
  )
}

/* Host onboarding */

export function ListEquipmentPage() {
  return (
    <PageIntro
      title="List equipment"
      description="
        Let your equipment work for you.
        Turn the things you already own
        into new earning opportunities.
      "
    >
      <Link
        to="/login"
        className={primaryLinkClass}
      >
        Sign in to get started

        <ArrowRight
          size={18}
          aria-hidden="true"
        />
      </Link>
    </PageIntro>
  )
}

/* Custom 404 page */

export function NotFoundPage() {
  return (
    <section
      className="
        mx-auto flex max-w-2xl
        flex-col items-center px-6
        py-20 text-center sm:py-28
      "
    >
      <div
        className="
          flex h-20 w-20
          items-center justify-center
          rounded-3xl bg-brand-100
          text-brand-700
        "
      >
        <Compass
          size={40}
          aria-hidden="true"
        />
      </div>

      <p
        className="
          mt-6 text-sm font-bold
          tracking-widest text-brand-700
        "
      >
        404
      </p>

      <h1
        className="
          mt-3 text-4xl font-bold
          tracking-tight text-brand-950
        "
      >
        Page not found
      </h1>

      <p
        className="
          mt-4 max-w-md
          leading-relaxed text-muted
        "
      >
        The page you're looking for may have
        moved or no longer exists.
      </p>

      <Link
        to="/"
        className={`${primaryLinkClass} mt-8`}
      >
        Back to home

        <ArrowRight
          size={18}
          aria-hidden="true"
        />
      </Link>
    </section>
  )
}