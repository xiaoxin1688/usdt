<!-- 底部 -->
<script setup>
import { useMainStore } from '@/store/index.js'
import { _toView } from '../../utils/public'
import { useRouter } from 'vue-router'
import { computed, reactive } from 'vue'
const router = useRouter()

const mainStore = useMainStore()
let currentTab = ref({})
const failedImages = reactive(new Set())

const iconNames = {
  home: 'wap-home-o',
  quote: 'chart-trending-o',
  trade: 'exchange',
  financial: 'gold-coin-o',
  trade_tab5: 'chart-trending-o',
  assets: 'balance-o'
}

const iconUrl = (item) => (currentTab.value.key === item.key ? item.checkedImgUrl : item.imgUrl)
const canShowImage = (url) =>
  !!url && !(location.protocol === 'https:' && url.startsWith('http:')) && !failedImages.has(url)

const getTabbarList = computed(() => {
  return mainStore.getTabbarList.filter((elem) => elem.isOpen)
})

console.log('getTabbarList', getTabbarList);


watch(
  router.currentRoute,
  (newVal) => {
    // currentTab.value = tabbarList.find((elem) => elem.pathName == newVal.name)
    currentTab.value = getTabbarList.value.find((elem) => elem.key == newVal.name.toLowerCase())
  },
  { immediate: true }
)
</script>

<template>
  <div class="tab-bar-box" v-if="currentTab.linkUrl !== '/trade'">
    <div class="tab-bar">
      <template v-for="item in getTabbarList" :key="item.key">
        <div class="item" @click="_toView(item.linkUrl)">
          <div class="itemTop">
            <image-load
              v-if="canShowImage(iconUrl(item))"
              :filePath="iconUrl(item)"
              class="tabbarImg"
              @error="failedImages.add(iconUrl(item))"
            />
            <van-icon
              v-else
              :name="iconNames[item.key] || 'apps-o'"
              :class="{ active: currentTab.key === item.key }"
              class="tabbarImg tabbarIcon"
            />
          </div>
          <div :class="{ name: true, active: currentTab.key == item.key }" class="text-ellipsis2">
            {{ _t18(item.key, ['paxpay', 'bitmake', 'latcoin']) }}
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.tab-bar-box {
  padding-bottom: constant(safe-area-inset-bottom); /* iOS 11.0 */
  padding-bottom: 10px;
  position: fixed;
  z-index: 9;
  background-color: var(--ex-home-tabbar-background-color);
  bottom: 0;
  left: 0;
  right: 0;
  margin: auto;
  width: var(--ex-max-width);
  border-top: 1px solid var(--ex-home-tabbar-border);
  .tab-bar {
    background-color: var(--ex-bgColor);
    display: flex;
    align-items: center;
    justify-content: center;

    .item {
      min-height: 70px;
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      // justify-content: center;
      .icon {
        font-size: 20px;
      }
      .name {
        display: flex;
        align-items: flex-start;
        font-size: 12px;
        text-align: center;
        color: var(--ex-passive-font-color);
        &.active {
          color: rgb(240, 185, 11)
        }
      }
      .itemTop {
        padding: 15px 0 5px;
      }
    }
  }
}
.tabbarImg {
  width: 20px;
  height: 20px;
}
.tabbarIcon {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: var(--ex-passive-font-color);
  &.active {
    color: rgb(240, 185, 11);
  }
}
</style>
