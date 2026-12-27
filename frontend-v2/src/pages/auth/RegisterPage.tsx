import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'

import {
  ArrowRight,
  CheckCircle2,
  Circle,
  Package,
} from 'lucide-react'

import { Button } from '../../components/ui/Button'
import { Input } from '../../components/ui/Input'
import authEquipment from '../../assets/auth-equipment.png'

export interface RegisterCredentials {
  name: string
  email: string
  password: string
  phone?: string
}

export interface RegisterPageProps {
  onRegister?: (
    credentials: RegisterCredentials,
  ) => Promise<void>

  onGoogleSignIn?: () => void
}

interface RegisterForm {
  name: string
  email: string
  phone: string
  password: string
  confirmPassword: string
}

type FieldName = keyof RegisterForm

type RegisterErrors = Partial<
  Record<FieldName, string>
>

const initialForm: RegisterForm = {
  name: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
}

const passwordPolicyMessage =
  'Password must contain at least 15 characters and must not exceed 72 UTF-8 bytes.'

function getPasswordRequirements(
  password: string,
) {
  return {
    minimumLength:
      Array.from(password).length >= 15,

    maximumBytes:
      new TextEncoder().encode(password).length <= 72,
  }
}

function validateRegistration(
  form: RegisterForm,
): RegisterErrors {
  const errors: RegisterErrors = {}

  const name = form.name.trim()
  const email = form.email.trim()
  const phone = form.phone.trim()

  const passwordRequirements =
    getPasswordRequirements(form.password)

  // Name validation

  if (!name) {
    errors.name = 'Name is required.'
  } else if (name.length > 100) {
    errors.name =
      'Name must not exceed 100 characters.'
  }

  // Email validation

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

  // Optional mobile number validation

  if (
    phone &&
    !/^\+[1-9][0-9]{7,14}$/.test(phone)
  ) {
    errors.phone =
      'Enter a valid international phone number.'
  }

  // Password validation

  if (!form.password.trim()) {
    errors.password = 'Password is required.'
  } else if (
    !passwordRequirements.minimumLength ||
    !passwordRequirements.maximumBytes
  ) {
    errors.password = passwordPolicyMessage
  }

  // Confirm password validation

  if (!form.confirmPassword.trim()) {
    errors.confirmPassword =
      'Confirm your password.'
  } else if (
    form.password !== form.confirmPassword
  ) {
    errors.confirmPassword =
      'Passwords do not match.'
  }

  return errors
}

interface PasswordRequirementProps {
  label: string
  met: boolean
}

function PasswordRequirement({
  label,
  met,
}: PasswordRequirementProps) {
  const Icon = met ? CheckCircle2 : Circle

  return (
    <li
      className={`
        flex items-center gap-2
        text-xs transition-colors
        ${
          met
            ? 'text-brand-700'
            : 'text-muted'
        }
      `}
    >
      <Icon
        size={15}
        aria-hidden="true"
      />

      <span>{label}</span>

      <span className="sr-only">
        {met ? 'Requirement met' : 'Not met'}
      </span>
    </li>
  )
}

export function RegisterPage({
  onRegister,
  onGoogleSignIn,
}: RegisterPageProps = {}) {
  const [form, setForm] =
    useState<RegisterForm>(initialForm)

  const [errors, setErrors] =
    useState<RegisterErrors>({})

  const [isSubmitting, setIsSubmitting] =
    useState(false)

  const [isCreated, setIsCreated] =
    useState(false)

  const [formError, setFormError] =
    useState('')

  const [notice, setNotice] =
    useState('')

  const passwordRequirements =
    getPasswordRequirements(form.password)

  const formDisabled =
    isSubmitting || isCreated

  function updateField(
    field: FieldName,
    value: string,
  ) {
    setForm((previous) => ({
      ...previous,
      [field]: value,
    }))

    setErrors((previous) => ({
      ...previous,
      [field]: '',
      ...(field === 'password'
        ? { confirmPassword: '' }
        : {}),
    }))

    setFormError('')
    setNotice('')
  }

  async function handleSubmit(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()

    if (formDisabled) {
      return
    }

    setFormError('')
    setNotice('')

    const validationErrors =
      validateRegistration(form)

    setErrors(validationErrors)

    if (
      Object.keys(validationErrors).length > 0
    ) {
      return
    }

    const credentials: RegisterCredentials = {
      name: form.name.trim(),
      email: form.email.trim(),
      password: form.password,
      ...(form.phone.trim()
        ? { phone: form.phone.trim() }
        : {}),
    }

    if (!onRegister) {
      setNotice(
        'Registration will be available once authentication is connected.',
      )
      return
    }

    setIsSubmitting(true)

    try {
      await onRegister(credentials)

      setIsCreated(true)

      setForm((previous) => ({
        ...previous,
        password: '',
        confirmPassword: '',
      }))
    } catch {
      setFormError(
        'Unable to create your account. Please try again.',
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

        {/* Desktop branding panel */}

        <div
          className="
            relative hidden overflow-hidden
            bg-gradient-to-br
            from-brand-950 via-brand-900
            to-brand-700 p-10 text-white
            lg:flex lg:flex-col
            lg:justify-start
          "
        >
          <div
            aria-hidden="true"
            className="
              pointer-events-none absolute
              -right-24 top-20 h-72 w-72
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
                mt-10 text-4xl font-bold
                leading-tight tracking-tight
                xl:text-5xl
              "
            >
              More possibilities.

              <span className="block text-brand-100">
                One account.
              </span>
            </h2>

            <p
              className="
                mt-5 max-w-md
                leading-relaxed text-white/80
              "
            >
              From your next big project to your
              next adventure, find the equipment
              you need and earn by sharing what
              you already own.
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
              relative z-10 text-sm
              font-medium text-white/80
            "
          >
            Rent what you need. Share what you own.
          </p>
        </div>

        {/* Registration form panel */}

        <div
          className="
            flex items-center justify-center
            px-6 py-10 sm:px-12 sm:py-12
          "
        >
          <div className="w-full max-w-md">
            <div className="mb-6">
              <h1
                id="register-heading"
                className="
                  text-3xl font-bold
                  tracking-tight text-brand-950
                  sm:text-4xl
                "
              >
                Create your account
              </h1>

              <p className="mt-3 text-sm text-muted">
                Unlock a world of possibilities.
                Rent and host with one account.
              </p>
            </div>

            <form
              noValidate
              aria-labelledby="register-heading"
              onSubmit={handleSubmit}
              className="space-y-4"
            >
              <Input
                label="Full name"
                name="name"
                placeholder="Enter your full name"
                autoComplete="name"
                required
                disabled={formDisabled}
                value={form.name}
                error={errors.name}
                onChange={(event) =>
                  updateField(
                    'name',
                    event.target.value,
                  )
                }
              />

              <Input
                label="Email address"
                type="email"
                name="email"
                placeholder="you@example.com"
                autoComplete="email"
                autoCapitalize="none"
                spellCheck={false}
                required
                disabled={formDisabled}
                value={form.email}
                error={errors.email}
                onChange={(event) =>
                  updateField(
                    'email',
                    event.target.value,
                  )
                }
              />

              <Input
                label="Mobile number (optional)"
                type="tel"
                name="phone"
                placeholder="+91XXXXXXXXXX"
                autoComplete="tel"
                helperText="Include your country code."
                disabled={formDisabled}
                value={form.phone}
                error={errors.phone}
                onChange={(event) =>
                  updateField(
                    'phone',
                    event.target.value,
                  )
                }
              />

              <Input
                label="Password"
                type="password"
                name="password"
                placeholder="Create a secure password"
                autoComplete="new-password"
                required
                disabled={formDisabled}
                value={form.password}
                error={errors.password}
                onChange={(event) =>
                  updateField(
                    'password',
                    event.target.value,
                  )
                }
              />

              {/* Live password requirements */}

              <ul
                aria-label="Password requirements"
                className="
                  space-y-2 rounded-xl
                  bg-slate-50 px-4 py-3
                "
              >
                <PasswordRequirement
                  label="At least 15 characters"
                  met={
                    passwordRequirements.minimumLength
                  }
                />

                <PasswordRequirement
                  label="No more than 72 UTF-8 bytes"
                  met={
                    form.password.length > 0 &&
                    passwordRequirements.maximumBytes
                  }
                />
              </ul>

              <Input
                label="Confirm password"
                type="password"
                name="confirmPassword"
                placeholder="Re-enter your password"
                autoComplete="new-password"
                required
                disabled={formDisabled}
                value={form.confirmPassword}
                error={errors.confirmPassword}
                onChange={(event) =>
                  updateField(
                    'confirmPassword',
                    event.target.value,
                  )
                }
              />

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

              {isCreated && (
                <div
                  role="status"
                  className="
                    flex items-center gap-2
                    rounded-xl border
                    border-brand-100 bg-brand-50
                    p-3 text-sm text-brand-800
                  "
                >
                  <CheckCircle2
                    size={20}
                    aria-hidden="true"
                  />

                  Account created. Sign in to continue.
                </div>
              )}

              <Button
                type="submit"
                size="lg"
                disabled={isCreated}
                isLoading={isSubmitting}
                className="w-full"
              >
                Create account

                {!isSubmitting && (
                  <ArrowRight
                    size={18}
                    aria-hidden="true"
                  />
                )}
              </Button>
            </form>

            {/* Google authentication */}

            <div className="my-5 flex items-center gap-4">
              <div className="h-px flex-1 bg-border" />

              <span className="text-xs text-muted">
                or continue with
              </span>

              <div className="h-px flex-1 bg-border" />
            </div>

            <Button
              type="button"
              variant="secondary"
              size="lg"
              disabled={formDisabled}
              onClick={handleGoogleSignIn}
              className="
                w-full border-border
                text-ink hover:bg-slate-50
              "
            >
              <span
                aria-hidden="true"
                className="text-lg font-bold text-blue-600"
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
                mt-6 text-center
                text-sm text-muted
              "
            >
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
          </div>
        </div>
      </div>
    </section>
  )
}