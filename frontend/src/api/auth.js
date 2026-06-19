import apiClient from './client'

export const login = async (data) => {
  const response = await apiClient.post('/api/auth/login', data)
  return response.data
}

export const getUserInfo = async (userId) => {
  const response = await apiClient.get(`/api/auth/user/${userId}`)
  return response.data
}