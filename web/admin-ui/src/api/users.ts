import request from '@/utils/request'

export const getStatus = () =>
  request({ url: '/shop/status', method: 'get' })

export const setStatus = (status: number) =>
  request({ url: `/shop/${status}`, method: 'put' })
