import { useEffect, useId, useRef, useState } from 'react'
import { Link, NavLink } from 'react-router'

import {
  Bell,
  CalendarDays,
  ChevronDown,
  Heart,
  LogOut,
  Menu,
  MessageCircle,
  Package,
  Plus,
  Settings,
  UserRound,
  X,
} from 'lucide-react'

export type MarketplaceMode = 'rent' | 'host'

interface NavbarUser {
  name: string
}

type NavbarProps =
  | {
      user?: null
      mode?: never
      onModeChange?: never
      onLogout?: never
    }
  | {
      user: NavbarUser
      mode: MarketplaceMode
      onModeChange: (mode: MarketplaceMode) => void
      onLogout: () => void
    }

interface ModeSwitchProps {
  mode: MarketplaceMode
  onChange: (mode: MarketplaceMode) => void
}

const marketplaceLinks = [
  { label: 'Browse equipment', path: '/equipment' },
  { label: 'How it works', path: '/how-it-works' },
]

const guestLinks = [
  { label: 'Sign in', path: '/login' },
  { label: 'Register', path: '/register' },
]

const accountLinks = [
  {
    label: 'My profile',
    path: '/profile',
    icon: UserRound,
  },
  {
    label: 'Saved equipment',
    path: '/saved',
    icon: Heart,
  },
  {
    label: 'My rentals',
    path: '/rentals',
    icon: CalendarDays,
  },
  {
    label: 'My listings',
    path: '/host/listings',
    icon: Package,
  },
  {
    label: 'Account settings',
    path: '/settings',
    icon: Settings,
  },
]

function getInitials(name: string) {
  return name
    .trim()
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join('') || 'U'
}

function ModeSwitch({
  mode,
  onChange,
}: ModeSwitchProps) {
  const modes: MarketplaceMode[] = ['rent', 'host']

  return (
    <div
      role="group"
      aria-label="Marketplace mode"
      className="
        inline-flex items-center
        rounded-full bg-brand-50 p-1
        ring-1 ring-brand-100
      "
    >
      {modes.map((item) => (
        <button
          key={item}
          type="button"
          aria-pressed={mode === item}
          onClick={() => onChange(item)}
          className={`
            rounded-full px-5 py-2
            text-sm font-semibold
            transition-all duration-200
            focus-visible:outline-none
            focus-visible:ring-2
            focus-visible:ring-brand-500
            ${
              mode === item
                ? 'bg-brand-700 text-white shadow-sm'
                : 'text-brand-800 hover:bg-brand-100'
            }
          `}
        >
          {item === 'rent' ? 'Rent' : 'Host'}
        </button>
      ))}
    </div>
  )
}

export function Navbar(
  props: NavbarProps = {},
) {
  const [menuOpen, setMenuOpen] = useState(false)
  const [accountOpen, setAccountOpen] =
    useState(false)

  const mobileMenuId = useId()
  const accountMenuId = useId()

  const accountRef = useRef<HTMLDivElement>(null)

  const accountButtonRef =
    useRef<HTMLButtonElement>(null)

  const mobileButtonRef =
    useRef<HTMLButtonElement>(null)

  const isAuthenticated = Boolean(props.user)

  function closeMenus() {
    setMenuOpen(false)
    setAccountOpen(false)
  }

  useEffect(() => {
    if (!accountOpen && !menuOpen) {
      return
    }

    function handlePointerDown(event: PointerEvent) {
      if (
        accountOpen &&
        event.target instanceof Node &&
        !accountRef.current?.contains(event.target)
      ) {
        setAccountOpen(false)
      }
    }

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        setMenuOpen(false)
        setAccountOpen(false)

        if (accountOpen) {
          accountButtonRef.current?.focus()
        } else {
          mobileButtonRef.current?.focus()
        }
      }
    }

    document.addEventListener(
      'pointerdown',
      handlePointerDown,
    )

    document.addEventListener(
      'keydown',
      handleKeyDown,
    )

    return () => {
      document.removeEventListener(
        'pointerdown',
        handlePointerDown,
      )

      document.removeEventListener(
        'keydown',
        handleKeyDown,
      )
    }
  }, [accountOpen, menuOpen])

  return (
    <header
      className="
        sticky top-0 z-50
        border-b border-border
        bg-white/95 backdrop-blur-xl
        shadow-sm
      "
    >
      <div
        className="
          mx-auto flex h-20 max-w-7xl
          items-center justify-between
          gap-4 px-4 sm:px-6 lg:px-8
        "
      >

        {/* Brand */}

        <Link
          to="/"
          onClick={closeMenus}
          className="
            group flex shrink-0
            items-center gap-2.5
          "
        >
          <div
            className="
              flex h-10 w-10
              items-center justify-center
              rounded-xl bg-brand-800
              text-white shadow-sm
              transition-transform
              motion-safe:group-hover:scale-105
            "
          >
            <Package
              size={23}
              aria-hidden="true"
            />
          </div>

          <span
            className="
              text-xl font-bold
              tracking-tight text-brand-950
              sm:text-2xl
            "
          >
            EquipRent
          </span>
        </Link>

        {/* Desktop navigation */}

        <nav
          aria-label="Main navigation"
          className="
            hidden flex-1
            items-center justify-end
            gap-5 lg:flex xl:gap-7
          "
        >
          {marketplaceLinks.map((link) => (
            <NavLink
              key={link.path}
              to={link.path}
              onClick={closeMenus}
              className={({ isActive }) => `
                whitespace-nowrap
                text-sm font-medium
                transition-colors
                hover:text-brand-700
                ${
                  isActive
                    ? 'text-brand-700'
                    : 'text-muted'
                }
              `}
            >
              {link.label}
            </NavLink>
          ))}

          {/* Authenticated navigation */}

          {props.user ? (
            <>
              <ModeSwitch
                mode={props.mode}
                onChange={props.onModeChange}
              />

              <Link
                to="/messages"
                aria-label="Messages"
                title="Messages"
                onClick={closeMenus}
                className="
                  rounded-xl p-2.5
                  text-brand-900
                  transition-colors
                  hover:bg-brand-50
                "
              >
                <MessageCircle
                  size={21}
                  aria-hidden="true"
                />
              </Link>

              <Link
                to="/notifications"
                aria-label="Notifications"
                title="Notifications"
                onClick={closeMenus}
                className="
                  rounded-xl p-2.5
                  text-brand-900
                  transition-colors
                  hover:bg-brand-50
                "
              >
                <Bell
                  size={21}
                  aria-hidden="true"
                />
              </Link>
            </>
          ) : (
            <>
              {/* Guest navigation */}

              {guestLinks.map((link) => (
                <NavLink
                  key={link.path}
                  to={link.path}
                  onClick={closeMenus}
                  className="
                    whitespace-nowrap
                    text-sm font-medium
                    text-brand-800
                    transition-colors
                    hover:text-brand-600
                  "
                >
                  {link.label}
                </NavLink>
              ))}

              <Link
                to="/list-equipment"
                onClick={closeMenus}
                className="
                  inline-flex items-center gap-2
                  whitespace-nowrap rounded-xl
                  bg-brand-700 px-5 py-3
                  text-sm font-semibold text-white
                  shadow-sm transition-all
                  hover:bg-brand-800
                  motion-safe:hover:-translate-y-0.5
                "
              >
                <Plus
                  size={18}
                  aria-hidden="true"
                />

                List equipment
              </Link>
            </>
          )}
        </nav>

        {/* Account and mobile controls */}

        <div className="flex items-center gap-2">

          {/* Single account menu */}

          {props.user && (
            <div
              ref={accountRef}
              className="relative"
            >
              <button
                ref={accountButtonRef}
                type="button"
                aria-label="Account menu"
                aria-expanded={accountOpen}
                aria-controls={
                  accountOpen
                    ? accountMenuId
                    : undefined
                }
                onClick={() => {
                  setMenuOpen(false)
                  setAccountOpen((open) => !open)
                }}
                className="
                  flex items-center gap-2
                  rounded-full p-1
                  transition-colors
                  hover:bg-brand-50
                  focus-visible:outline-none
                  focus-visible:ring-2
                  focus-visible:ring-brand-500
                "
              >
                <span
                  className="
                    flex h-10 w-10
                    items-center justify-center
                    rounded-full bg-brand-100
                    text-sm font-bold text-brand-900
                  "
                >
                  {getInitials(props.user.name)}
                </span>

                <ChevronDown
                  size={16}
                  aria-hidden="true"
                  className={`
                    hidden text-brand-800
                    transition-transform sm:block
                    ${
                      accountOpen
                        ? 'rotate-180'
                        : ''
                    }
                  `}
                />
              </button>

              {/* Account dropdown */}

              {accountOpen && (
                <nav
                  id={accountMenuId}
                  aria-label="Account navigation"
                  className="
                    absolute right-0 top-full
                    z-50 mt-3
                    w-64 overflow-hidden
                    rounded-2xl border border-border
                    bg-white shadow-xl
                    motion-safe:animate-[equiprent-menu-in_180ms_ease-out]
                  "
                >
                  <div
                    className="
                      border-b border-border
                      bg-brand-50/70 p-4
                    "
                  >
                    <p
                      className="
                        font-semibold
                        text-brand-950
                      "
                    >
                      {props.user.name}
                    </p>

                    <p className="mt-1 text-xs text-muted">
                      Your EquipRent account
                    </p>
                  </div>

                  <div className="space-y-1 p-2">
                    {accountLinks.map((link) => {
                      const Icon = link.icon

                      return (
                        <Link
                          key={link.path}
                          to={link.path}
                          onClick={closeMenus}
                          className="
                            flex items-center gap-3
                            rounded-xl px-3 py-2.5
                            text-sm font-medium
                            text-ink transition-colors
                            hover:bg-brand-50
                            hover:text-brand-800
                          "
                        >
                          <Icon
                            size={18}
                            aria-hidden="true"
                            className="text-brand-700"
                          />

                          {link.label}
                        </Link>
                      )
                    })}
                  </div>

                  <div
                    className="
                      border-t border-border p-2
                    "
                  >
                    <button
                      type="button"
                      onClick={() => {
                        closeMenus()
                        props.onLogout()
                      }}
                      className="
                        flex w-full items-center
                        gap-3 rounded-xl px-3 py-3
                        text-sm font-semibold
                        text-red-600
                        transition-colors
                        hover:bg-red-50
                      "
                    >
                      <LogOut
                        size={18}
                        aria-hidden="true"
                      />

                      Logout
                    </button>
                  </div>
                </nav>
              )}
            </div>
          )}

          {/* Mobile menu toggle */}

          <button
            ref={mobileButtonRef}
            type="button"
            aria-label={
              menuOpen ? 'Close menu' : 'Open menu'
            }
            aria-expanded={menuOpen}
            aria-controls={
              menuOpen ? mobileMenuId : undefined
            }
            onClick={() => {
              setAccountOpen(false)
              setMenuOpen((open) => !open)
            }}
            className="
              flex h-11 w-11
              items-center justify-center
              rounded-xl border border-border
              text-brand-900
              transition-colors
              hover:bg-brand-50
              focus-visible:outline-none
              focus-visible:ring-2
              focus-visible:ring-brand-500
              lg:hidden
            "
          >
            {menuOpen ? (
              <X
                size={24}
                aria-hidden="true"
              />
            ) : (
              <Menu
                size={24}
                aria-hidden="true"
              />
            )}
          </button>
        </div>
      </div>

      {/* Mobile navigation */}

      {menuOpen && (
        <nav
          id={mobileMenuId}
          aria-label="Mobile navigation"
          className="
            border-t border-border
            bg-white px-4 pb-5 pt-3
            motion-safe:animate-[equiprent-menu-in_180ms_ease-out]
            lg:hidden
          "
        >
          <div className="flex flex-col gap-2">

            {isAuthenticated && props.user && (
              <div
                className="
                  mb-3 flex justify-center
                  border-b border-border pb-4
                "
              >
                <ModeSwitch
                  mode={props.mode}
                  onChange={(mode) => {
                    props.onModeChange(mode)
                    closeMenus()
                  }}
                />
              </div>
            )}

            {marketplaceLinks.map((link) => (
              <NavLink
                key={link.path}
                to={link.path}
                onClick={closeMenus}
                className={({ isActive }) => `
                  rounded-xl px-4 py-3
                  text-sm font-medium
                  transition-colors
                  hover:bg-brand-50
                  ${
                    isActive
                      ? 'bg-brand-50 text-brand-800'
                      : 'text-ink'
                  }
                `}
              >
                {link.label}
              </NavLink>
            ))}

            {props.user ? (
              <>
                <Link
                  to="/messages"
                  onClick={closeMenus}
                  className="
                    flex items-center gap-3
                    rounded-xl px-4 py-3
                    text-sm font-medium
                    text-ink hover:bg-brand-50
                  "
                >
                  <MessageCircle
                    size={20}
                    aria-hidden="true"
                  />

                  Messages
                </Link>

                <Link
                  to="/notifications"
                  onClick={closeMenus}
                  className="
                    flex items-center gap-3
                    rounded-xl px-4 py-3
                    text-sm font-medium
                    text-ink hover:bg-brand-50
                  "
                >
                  <Bell
                    size={20}
                    aria-hidden="true"
                  />

                  Notifications
                </Link>
              </>
            ) : (
              <>
                {guestLinks.map((link) => (
                  <Link
                    key={link.path}
                    to={link.path}
                    onClick={closeMenus}
                    className="
                      rounded-xl px-4 py-3
                      text-sm font-medium
                      text-ink hover:bg-brand-50
                    "
                  >
                    {link.label}
                  </Link>
                ))}

                <Link
                  to="/list-equipment"
                  onClick={closeMenus}
                  className="
                    mt-2 flex items-center
                    justify-center gap-2
                    rounded-xl bg-brand-700
                    px-4 py-3 font-semibold
                    text-white hover:bg-brand-800
                  "
                >
                  <Plus
                    size={18}
                    aria-hidden="true"
                  />

                  List equipment
                </Link>
              </>
            )}
          </div>
        </nav>
      )}
    </header>
  )
}