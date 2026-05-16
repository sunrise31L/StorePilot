import request from '@/utils/request'

export const getStatus = () =>
  request({ url: '/shop/status', method: 'get' })

export const setStatus = (data: any) =>
  request({ url: `/shop/${data}`, method: 'put', data })
