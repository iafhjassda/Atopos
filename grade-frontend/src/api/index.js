import request from './request'

export const get = (url, params) => request.get(url, { params })
export const post = (url, data, params) => request.post(url, data, { params })
export const put = (url, data) => request.put(url, data)
export const del = (url) => request.delete(url)

export const authApi = {
  login: data => post('/auth/login', data),
  info: () => get('/auth/info'),
  logout: () => post('/auth/logout'),
  password: data => put('/auth/password', data)
}

export const commonApi = {
  options: () => get('/common/options')
}

export const statApi = {
  overview: () => get('/stats/overview'),
  distribution: params => get('/stats/distribution', params),
  majorAverage: params => get('/stats/major-average', params),
  semesterTrend: () => get('/stats/semester-trend'),
  scoreStatus: () => get('/stats/score-status'),
  ranking: params => get('/stats/ranking', params)
}

export const teacherApi = {
  classes: params => get('/teacher/classes', params),
  scores: params => get('/teacher/scores', params),
  saveScores: data => put('/teacher/scores', data),
  submit: tcId => post(`/teacher/scores/submit/${tcId}`),
  analysis: tcId => get(`/teacher/analysis/${tcId}`)
}

export const studentApi = {
  scores: params => get('/student/scores', params),
  transcript: () => get('/student/transcript'),
  ranking: params => get('/student/ranking', params),
  timetable: params => get('/student/timetable', params)
}

export const tcApi = {
  page: params => get('/teaching-classes', params),
  detail: id => get(`/teaching-classes/${id}`),
  save: data => (data.id ? put('/teaching-classes', data) : post('/teaching-classes', data)),
  remove: id => del(`/teaching-classes/${id}`),
  generate: (id, classId) => post(`/teaching-classes/${id}/generate`, null, { classId }),
  publish: id => post(`/teaching-classes/${id}/publish`),
  returnToEntry: id => post(`/teaching-classes/${id}/return`),
  status: id => get(`/teaching-classes/${id}/status`)
}

export const noticeApi = {
  visible: () => get('/notices'),
  all: () => get('/notices/all'),
  save: data => (data.id ? put('/notices', data) : post('/notices', data)),
  remove: id => del(`/notices/${id}`),
  logs: () => get('/notices/logs')
}

