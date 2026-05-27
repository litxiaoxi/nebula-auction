import request from '@/utils/request'

// 获取邮箱验证码
export function getCode(email: string) {
  return request({
    url: '/auth/code',
    method: 'get',
    params: { email }
  })
}

// 用户注册
export function register(data: any) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 用户登录
export function login(data: any) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 修改密码
export function changePassword(oldPassword: string, newPassword: string) {
  return request({
    url: '/auth/changePassword',
    method: 'put',
    params: { oldPassword, newPassword }
  })
}

// 修改邮箱
export function changeEmail(password: string, newEmail: string, code: string) {
  return request({
    url: '/auth/changeEmail',
    method: 'put',
    params: { password, newEmail, code }
  })
}

// 忘记密码 - 通过邮箱验证码重置密码
export function resetPassword(email: string, code: string, newPassword: string, captchaId?: string) {
  return request({
    url: '/auth/resetPassword',
    method: 'post',
    params: { email, code, newPassword, captchaId }
  })
}

// 获取滑块验证码
export function getCaptcha() {
  return request({
    url: '/auth/captcha',
    method: 'get'
  })
}

// 校验滑块位置
export function verifyCaptcha(captchaId: string, xPosition: number) {
  return request({
    url: '/auth/captcha/verify',
    method: 'post',
    data: { captchaId, xPosition }
  })
}
