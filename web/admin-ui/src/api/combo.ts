import request from '@/utils/request'

export const getComboPage = (params: any) =>
  request({ url: '/combo/page', method: 'get', params })

export const deleteCombo = (ids: string) =>
  request({ url: '/combo', method: 'delete', params: { ids } })

export const editCombo = (params: any) =>
  request({ url: '/combo', method: 'put', data: { ...params } })

export const addCombo = (params: any) =>
  request({ url: '/combo', method: 'post', data: { ...params } })

export const queryComboById = (id: string | (string | null)[]) =>
  request({ url: `/combo/${id}`, method: 'get' })

export const comboStatusByStatus = (params: any) =>
  request({ url: `/combo/status/${params.status}`, method: 'post', params: { id: params.ids } })
