import type { AuthResponse, UserProfile } from '../types'

const TOKEN_KEY = 'stalllease.accessToken'
const USER_KEY = 'stalllease.user'

export function getAccessToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function getStoredUser(): UserProfile | null {
  const rawUser = localStorage.getItem(USER_KEY)
  if (!rawUser) {
    return null
  }

  try {
    return JSON.parse(rawUser) as UserProfile
  } catch {
    clearAuthSession()
    return null
  }
}

export function saveAuthSession(response: AuthResponse) {
  localStorage.setItem(TOKEN_KEY, response.accessToken)
  saveUserProfile(response.user)
}

export function saveUserProfile(user: UserProfile) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearAuthSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}
