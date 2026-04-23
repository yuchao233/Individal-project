import request from '@/utils/request'

export function uploadFile(formData) {
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadMultipleFiles(files) {
  const formData = new FormData()
  files.forEach(file => {
    formData.append('files', file)
  })
  return request.post('/file/uploadMultiple', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
