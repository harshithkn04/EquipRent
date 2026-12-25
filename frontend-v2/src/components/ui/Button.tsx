import type { ComponentPropsWithoutRef } from 'react'

export type ButtonVariant =
  | 'primary'
  | 'secondary'
  | 'ghost'
  | 'danger'

export type ButtonSize = 'sm' | 'md' | 'lg'

export type ButtonProps = ComponentPropsWithoutRef<'button'> & {
  variant?: ButtonVariant
  size?: ButtonSize
  isLoading?: boolean
}

const variantStyles: Record<ButtonVariant, string> = {
  primary:
    'bg-brand-700 text-white shadow-sm enabled:hover:bg-brand-800',

  secondary:
    'border border-brand-700 bg-white text-brand-800 enabled:hover:bg-brand-50',

  ghost:
    'bg-transparent text-brand-800 enabled:hover:bg-brand-50',

  danger:
    'bg-red-600 text-white enabled:hover:bg-red-700',
}

const sizeStyles: Record<ButtonSize, string> = {
  sm: 'min-h-9 px-3 py-2 text-sm',
  md: 'min-h-11 px-5 py-2.5 text-sm',
  lg: 'min-h-12 px-7 py-3 text-base',
}

export function Button({
  children,
  variant = 'primary',
  size = 'md',
  isLoading = false,
  disabled = false,
  type = 'button',
  className = '',
  ...props
}: ButtonProps) {
  return (
    <button
      {...props}
      type={type}
      disabled={disabled || isLoading}
      aria-busy={isLoading || undefined}
      className={`
        inline-flex items-center justify-center gap-2
        rounded-xl font-semibold
        cursor-pointer
        transition-all duration-200
        enabled:active:scale-[0.98]
        focus-visible:outline-none
        focus-visible:ring-2
        focus-visible:ring-brand-500
        focus-visible:ring-offset-2
        disabled:cursor-not-allowed
        disabled:opacity-50
        motion-reduce:transition-none
        motion-reduce:active:scale-100
        ${variantStyles[variant]}
        ${sizeStyles[size]}
        ${className}
      `}
    >
      {isLoading && (
        <span
          aria-hidden="true"
          className="
            h-4 w-4 shrink-0 rounded-full
            border-2 border-current border-r-transparent
            motion-safe:animate-spin
          "
        />
      )}

      {children}
    </button>
  )
}