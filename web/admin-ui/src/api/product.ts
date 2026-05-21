import request from '@/utils/request'

export const getProductPage = (params: any) =>
  request({ url: '/product/page', method: 'get', params })

export const deleteProduct = (ids: string) =>
  request({ url: '/product', method: 'delete', params: { ids } })

export const editProduct = (params: any) =>
  request({ url: '/product', method: 'put', data: { ...params } })

export const addProduct = (params: any) =>
  request({ url: '/product', method: 'post', data: { ...params } })

export const queryProductById = (id: string | (string | null)[]) =>
  request({ url: `/product/${id}`, method: 'get' })

export const getCategoryList = (params: any) =>
  request({ url: '/category/list', method: 'get', params })

export const queryProductList = (params: any) =>
  request({ url: '/product/list', method: 'get', params })

export const productStatusByStatus = (params: any) =>
  request({ url: `/product/status/${params.status}`, method: 'post', params: { id: params.id } })

export const productCategoryList = (params: any) =>
  request({ url: '/category/list', method: 'get', params: { ...params } })
