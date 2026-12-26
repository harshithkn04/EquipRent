import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { ArrowRight, Package } from 'lucide-react'

import { Button } from '../../components/ui/Button'
import { Input } from '../../components/ui/Input'
import authEquipment from '../../assets/auth-equipment.png'

export interface LoginCredentials {
  email: string
  password: string
}

export interface LoginPageProps {
  onSignIn?: (
    credentials: LoginCredentials,
  ) => Promise<void>

  onGoogleSignIn?: () => void
}

interface LoginErrors {
  email?: string
  password?: string
}

function validateCredentials(
  credentials: LoginCredentials,
): LoginErrors {
  const errors: LoginErrors = {}

  const email = credentials.email.trim()
  const password = credentials.password

  if (!email) {
    errors.email = 'Email is required.'
  } else if (email.length > 255) {
    errors.email =
      'Email must not exceed 255 characters.'
  } else if (
    !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
  ) {
    errors.email =
      'Enter a valid email address.'
  }

  if (!password.trim()) {
    errors.password = 'Password is required.'
  } else if (
    new TextEncoder().encode(password).length > 72
  ) {
    errors.password =
      'Password must not exceed 72 UTF-8 bytes.'
  }

  return errors
}

export function LoginPage({
  onSignIn,
  onGoogleSignIn,
}: LoginPageProps = {}) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  const [errors, setErrors] =
    useState<LoginErrors>({})

  const [formError, setFormError] = useState('')
  const [notice, setNotice] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function handleSubmit(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()

    if (isSubmitting) {
      return
    }

    setFormError('')
    setNotice('')

    const credentials = {
      email: email.trim(),
      password,
    }

    const validationErrors =
      validateCredentials(credentials)

    setErrors(validationErrors)

    if (
      Object.keys(validationErrors).length > 0
    ) {
      return
    }

    if (!onSignIn) {
      setNotice(
        'Sign in will be available once authentication is connected.',
      )
      return
    }

    setIsSubmitting(true)

    try {
      await onSignIn(credentials)
    } catch {
      setFormError(
        'Unable to sign in. Please check your credentials and try again.',
      )
    } finally {
      setIsSubmitting(false)
    }
  }

  function handleGoogleSignIn() {
    setFormError('')
    setNotice('')

    if (!onGoogleSignIn) {
      setNotice(
        'Google sign-in will be available once authentication is connected.',
      )
      return
    }

    try {
      onGoogleSignIn()
    } catch {
      setFormError(
        'Unable to start Google sign-in. Please try again.',
      )
    }
  }

  return (
    <section
      className="
        mx-auto max-w-7xl
        px-4 py-8 sm:px-6
        sm:py-12 lg:px-8
      "
    >
      <div
        className="
          grid overflow-hidden
          rounded-3xl border border-border
          bg-white shadow-sm
          lg:grid-cols-2
          motion-safe:animate-[equiprent-menu-in_250ms_ease-out]
        "
      >

        {/* Desktop branding and artwork */}

        <div
          className="
            relative hidden overflow-hidden
            bg-gradient-to-br
            from-brand-950 via-brand-900
            to-brand-700
            p-10 text-white
            lg:flex lg:flex-col
            lg:justify-between
          "
        >
          <div
            aria-hidden="true"
            className="
              pointer-events-none absolute
              -right-24 top-16 h-72 w-72
              rounded-full bg-white/5
            "
          />

          <div
            aria-hidden="true"
            className="
              pointer-events-none absolute
              -bottom-32 -left-20
              h-96 w-96 rounded-full
              bg-brand-500/20
            "
          />

          <div className="relative z-10">

            <div className="flex items-center gap-3">
              <div
                className="
                  flex h-12 w-12 items-center
                  justify-center rounded-xl
                  bg-white/10
                "
              >
                <Package
                  size={27}
                  aria-hidden="true"
                />
              </div>

              <span className="text-2xl font-bold">
                EquipRent
              </span>
            </div>

            <h2
              className="
                mt-10 max-w-lg text-4xl
                font-bold leading-tight
                tracking-tight xl:text-5xl
              "
            >
              Own less.
              <span className="block text-brand-100">
                Experience more.
              </span>
            </h2>

            <p
              className="
                mt-5 max-w-md text-base
                leading-relaxed text-white/80
              "
            >
              Discover equipment for your next
              adventure, project or passion.
              Rent what you need and share
              what you own.
            </p>
          </div>

          <img
            src={authEquipment}
            alt="Drone, drill, camping tent, camera and laptop"
            width={1536}
            height={1024}
            className="
              relative z-10 my-6
              w-full object-contain
              drop-shadow-2xl
            "
          />

          <p
            className="
              relative z-10
              text-sm font-medium text-white/80
            "
          >
            One account. Endless possibilities.
          </p>
        </div>

        {/* Sign-in form */}

        <div
          className="
            flex items-center justify-center
            px-6 py-10
            sm:px-12 sm:py-14
          "
        >
          <div className="w-full max-w-md">

            <div className="mb-8">
              <h1
                id="login-heading"
                className="
                  text-3xl font-bold
                  tracking-tight text-brand-950
                  sm:text-4xl
                "
              >
                Sign in
              </h1>

              <p className="mt-3 text-base text-muted">
                Good to see you again!
              </p>

              <p className="mt-1 text-sm text-muted">
                Sign in to your EquipRent account.
              </p>
            </div>

            <form
              noValidate
              aria-labelledby="login-heading"
              onSubmit={handleSubmit}
              className="space-y-5"
            >
              <Input
                label="Email address"
                type="email"
                name="email"
                placeholder="you@example.com"
                autoComplete="email"
                autoCapitalize="none"
                spellCheck={false}
                required
                disabled={isSubmitting}
                value={email}
                error={errors.email}
                onChange={(event) => {
                  setEmail(event.target.value)

                  setErrors((previous) => ({
                    ...previous,
                    email: '',
                  }))

                  setFormError('')
                  setNotice('')
                }}
              />

              <Input
                label="Password"
                type="password"
                name="password"
                placeholder="Enter your password"
                autoComplete="current-password"
                required
                disabled={isSubmitting}
                value={password}
                error={errors.password}
                onChange={(event) => {
                  setPassword(event.target.value)

                  setErrors((previous) => ({
                    ...previous,
                    password: '',
                  }))

                  setFormError('')
                  setNotice('')
                }}
              />

              <div className="flex justify-end">
                <Link
                  to="/forgot-password"
                  className="
                    text-sm font-semibold
                    text-brand-700 hover:underline
                  "
                >
                  Forgot password?
                </Link>
              </div>

              {formError && (
                <div
                  role="alert"
                  className="
                    rounded-xl border
                    border-red-200 bg-red-50
                    p-3 text-sm text-red-700
                  "
                >
                  {formError}
                </div>
              )}

              <Button
                type="submit"
                size="lg"
                isLoading={isSubmitting}
                className="w-full"
              >
                Sign in

                {!isSubmitting && (
                  <ArrowRight
                    size={18}
                    aria-hidden="true"
                  />
                )}
              </Button>
            </form>

            {/* Authentication divider */}

            <div
              className="
                my-6 flex items-center gap-4
              "
            >
              <div
                className="
                  h-px flex-1 bg-border
                "
              />

              <span className="text-xs text-muted">
                or continue with
              </span>

              <div
                className="
                  h-px flex-1 bg-border
                "
              />
            </div>

            {/* Google sign-in */}

            <Button
              type="button"
              variant="secondary"
              size="lg"
              disabled={isSubmitting}
              onClick={handleGoogleSignIn}
              className="
                w-full border-border
                text-ink hover:bg-slate-50
              "
            >
              <span
                aria-hidden="true"
                className="
                  text-lg font-bold
                  text-blue-600
                "
              >
                G
              </span>

              Continue with Google
            </Button>

            {notice && (
              <div
                role="status"
                className="
                  mt-4 rounded-xl
                  border border-brand-100
                  bg-brand-50 p-3
                  text-sm text-brand-800
                "
              >
                {notice}
              </div>
            )}

            <p
              className="
                mt-8 text-center
                text-sm text-muted
              "
            >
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

          </div>
        </div>
      </div>
    </section>
  )
}