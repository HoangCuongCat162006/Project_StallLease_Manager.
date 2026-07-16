import { useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { getCurrentUser, loginUser, registerUser, verifyEmailUser } from '../lib/api'
import {
  clearAuthSession,
  getAccessToken,
  getStoredUser,
  saveAuthSession,
  saveUserProfile,
} from '../lib/session'
import type { UserProfile } from '../types'
import { AuthContext, type AuthContextValue } from './AuthContextCore'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => getAccessToken())
  const [user, setUser] = useState<UserProfile | null>(() => getStoredUser())
  const [booting, setBooting] = useState(() => Boolean(getAccessToken()))

  useEffect(() => {
    let active = true

    async function refreshUser() {
      if (!token) {
        setBooting(false)
        return
      }

      try {
        const profile = await getCurrentUser()
        if (active) {
          setUser(profile)
          saveUserProfile(profile)
        }
      } catch {
        clearAuthSession()
        if (active) {
          setToken(null)
          setUser(null)
        }
      } finally {
        if (active) {
          setBooting(false)
        }
      }
    }

    refreshUser()

    return () => {
      active = false
    }
  }, [token])

  const value = useMemo<AuthContextValue>(() => {
    return {
      user,
      token,
      booting,
      login: async (payload) => {
        const response = await loginUser(payload)
        saveAuthSession(response)
        setToken(response.accessToken)
        setUser(response.user)
        return response
      },
      register: async (payload) => {
        return registerUser(payload)
      },
      verifyEmail: async (payload) => {
        const response = await verifyEmailUser(payload)
        saveAuthSession(response)
        setToken(response.accessToken)
        setUser(response.user)
        return response
      },
      logout: () => {
        clearAuthSession()
        setToken(null)
        setUser(null)
      },
    }
  }, [booting, token, user])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
