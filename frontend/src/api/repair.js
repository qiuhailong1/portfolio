import apiClient from './client'

export const submitRepair = async (data) => {
  const response = await apiClient.post('/api/repair/submit', data)
  return response.data
}

export const getRepairList = async (userId) => {
  const response = await apiClient.get(`/api/repair/user/${userId}`)
  return response.data
}

export const getAllRepairOrders = async () => {
  const response = await apiClient.get('/api/repair/all')
  return response.data
}

export const acceptRepair = async (orderId) => {
  const response = await apiClient.post(`/api/repair/accept/${orderId}`)
  return response.data
}

export const completeRepair = async (orderId) => {
  const response = await apiClient.post(`/api/repair/complete/${orderId}`)
  return response.data
}