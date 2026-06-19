import apiClient from './client'

export const getVisitorList = async (userId) => {
  const response = await apiClient.get(`/api/visitor/resident/${userId}`)
  return response.data
}

export const applyVisitor = async (data) => {
  const response = await apiClient.post('/api/visitor/apply', data)
  return response.data
}

export const getPendingVisitors = async () => {
  const response = await apiClient.get('/api/visitor/pending')
  return response.data
}

export const approveVisitor = async (visitorId) => {
  const response = await apiClient.put(`/api/visitor/approve/${visitorId}`)
  return response.data
}

export const rejectVisitor = async (visitorId) => {
  const response = await apiClient.put(`/api/visitor/reject/${visitorId}`)
  return response.data
}
