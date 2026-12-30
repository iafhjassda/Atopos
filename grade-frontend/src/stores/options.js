import { defineStore } from 'pinia'
import { commonApi } from '@/api'

export const useOptionsStore = defineStore('options', {
  state: () => ({
    majors: [], classes: [], courses: [], teachers: [], semesters: [],
    currentSemester: null, roles: [], courseTypes: [], scoreStatus: [],
    classStatus: [], defaultPassword: 'grade', loaded: false
  }),
  actions: {
    async load(force = false) {
      if (this.loaded && !force) return
      const data = await commonApi.options()
      Object.assign(this, data)
      this.loaded = true
    },
    majorName(id) { return this.majors.find(m => m.id === id)?.majorName || '-' },
    className(id) { return this.classes.find(c => c.id === id)?.className || '-' },
    courseName(id) { return this.courses.find(c => c.id === id)?.courseName || '-' },
    teacherName(id) { return this.teachers.find(t => t.id === id)?.name || '-' },
    semesterName(id) { return this.semesters.find(s => s.id === id)?.semesterName || '-' }
  }
})

