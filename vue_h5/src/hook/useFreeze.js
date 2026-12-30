import { useUserStore } from '@/store/user/index'
import { dispatchCustomEvent } from '@/utils'

export const useFreeze = (purchase = false) => {
  const userStore = useUserStore()

  const _isFreeze = (platform = []) => {
    if (purchase) {
      if (userStore.userInfo.user?.purchaseDisabled === 1) {
        dispatchCustomEvent('event_purchaseBlocked')
        return false
      }
      return true
    }
    if (platform.includes(__config._APP_ENV) && userStore.userInfo.user?.status) {
      dispatchCustomEvent('event_freezePopup')
    } else {
      return true
    }
    return false
  }
  return {
    _isFreeze
  }
}
