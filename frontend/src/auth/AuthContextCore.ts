import { createContext } from 'react'
import type { LoginPayload, RegisterPayload } from '../lib/api'
import type { AuthResponse, UserProfile } from '../types'

export interface AuthContextValue {
  user: UserProfile | null
  token: string | null
  booting: boolean
  login: (payload: LoginPayload) => Promise<AuthResponse>
  register: (payload: RegisterPayload) => Promise<AuthResponse>
  logout: () => void
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined)
