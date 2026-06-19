import apiClient from './client'

export const getAnnouncementList = async () => {
  const response = await apiClient.get('/api/announcement/list')
  return response.data
}

export const publishAnnouncement = async (data) => {
  const response = await apiClient.post('/api/announcement/publish', data)
  return response.data
}

export const deleteAnnouncement = async (id) => {
  const response = await apiClient.delete(`/api/announcement/${id}`)
  return response.data
}