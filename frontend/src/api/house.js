import apiClient from './client'

export const getHouseList = async (userId) => {
  const response = await apiClient.get(`/api/resident/house/list?userId=${userId}`)
  return response.data
}

export const bindHouse = async (data) => {
  const response = await apiClient.post('/api/resident/house/bind', data)
  return response.data
}

export const unbindHouse = async (houseId) => {
  const response = await apiClient.delete(`/api/resident/house/unbind/${houseId}`)
  return response.data
}