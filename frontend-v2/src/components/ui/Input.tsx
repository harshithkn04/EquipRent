import { useId, useState } from 'react'
import type { ComponentPropsWithoutRef } from 'react'
import { Eye, EyeOff } from 'lucide-react'

export type InputProps = ComponentPropsWithoutRef<'input'> & {
  label: string
  error?: string
  helperText?: string
}

export function Input({
  id,
  label,
  error,
  helperText,
  type = 'text',
  disabled = false,
  required = false,
  className = '',
  'aria-describedby': externalDescription,
  'aria-invalid': externalInvalid,
  ...props
}: InputProps) {
  const generatedId = useId()
  const [passwordVisible, setPasswordVisible] = useState(false)

  const inputId = id ?? generatedId
  const errorId = `${inputId}-error`
  const helperId = `${inputId}-helper`

  const isPassword = type === 'password'

  const inputType =
    isPassword && passwordVisible ? 'text' : type

  const descriptionIds = [
    externalDescription,
    helperText && helperId,
    error && errorId,
  ]
    .filter(Boolean)
    .join(' ')

  return (
    <div className="flex w-full flex-col gap-1.5">

      <label
        htmlFor={inputId}
        className="text-sm font-semibold text-ink"
      >
        {label}

        {required && (
          <span
            aria-hidden="true"
            className="ml-1 text-red-500"
          >
            *
          </span>
        )}
      </label>

      <div className="relative">

        <input
          {...props}
          id={inputId}
          type={inputType}
          disabled={disabled}
          required={required}
          aria-invalid={error ? true : externalInvalid}
          aria-describedby={descriptionIds || undefined}
          className={`
            min-h-12 w-full rounded-xl border
            bg-white px-4 py-3 text-sm text-ink
            placeholder:text-muted
            outline-none transition-all duration-200

            disabled:cursor-not-allowed
            disabled:bg-slate-100
            disabled:opacity-60

            motion-reduce:transition-none

            ${
              error
                ? 'border-red-500 focus:border-red-500 focus:ring-4 focus:ring-red-100'
                : 'border-border focus:border-brand-500 focus:ring-4 focus:ring-brand-100'
            }

            ${isPassword ? 'pr-12' : ''}

            ${className}
          `}
        />

        {isPassword && (
          <button
            type="button"
            disabled={disabled}
            onClick={() =>
              setPasswordVisible((visible) => !visible)
            }
            aria-label={
              passwordVisible
                ? 'Hide password'
                : 'Show password'
            }
            className="
              absolute right-3 top-1/2
              -translate-y-1/2
              rounded-lg p-2
              text-muted
              transition-colors
              hover:bg-brand-50
              hover:text-brand-700
              focus-visible:outline-none
              focus-visible:ring-2
              focus-visible:ring-brand-500
              disabled:cursor-not-allowed
              disabled:opacity-50
            "
          >
            {passwordVisible ? (
              <EyeOff size={18} aria-hidden="true" />
            ) : (
              <Eye size={18} aria-hidden="true" />
            )}
          </button>
        )}
      </div>

      {helperText && (
        <p
          id={helperId}
          className="text-xs leading-relaxed text-muted"
        >
          {helperText}
        </p>
      )}

      {error && (
        <p
          id={errorId}
          role="alert"
          className="text-xs font-medium text-red-600"
        >
          {error}
        </p>
      )}
    </div>
  )
}