import request from '@/utils/request'

export function getCustomerDuplicateCount() {
  return request({
    url: '/bussiness/customerDuplicate/count',
    method: 'get'
  })
}

export function checkCustomerDuplicate(params) {
  return request({
    url: '/bussiness/customerDuplicate/check',
    method: 'get',
    params
  })
}
