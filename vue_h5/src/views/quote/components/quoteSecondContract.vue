<!-- 行情——>秒合约 -->
<template>
  <div>
    <Filter :list="currentCoinList" @toSort="toSort" />
    <div v-if="currentList.length" class="currentCoinListStyle">
      <CurrencyItem
        v-for="(item, index) in filterKeyCoin(currentList, searchName)"
        :key="index"
        :currencyItem="item"
        @click="linkTo(item)"
      >
      </CurrencyItem>
    </div>
  </div>
</template>

<script setup>
import { filterKeyCoin } from '@/utils/filters'
import Filter from './common/filter.vue'
import CurrencyItem from '@/components/CurrencyList/currencyItem.vue'
import { useTradeStore } from '@/store/trade'
import { useMainStore } from '@/store/index'
const props = defineProps({
  searchName: {
    type: String
  }
})
const tradeStore = useTradeStore()
const mainStore = useMainStore()
const currentCoinList = computed(() => {
  let tempList = tradeStore.secondContractCoinList
  return tempList
})
const currentList = ref(tradeStore.secondContractCoinList)
const toSort = (v) => {
  currentList.value = v
}
import { useRouter } from 'vue-router'
const router = useRouter()
const linkTo=(item)=>{
  mainStore.setTradeFlag(0)
  router.push(`/trade?symbol=${item.coin}&tab=secondContract`)
}
</script>

<style lang="scss" scoped>
.currentCoinListStyle {
  padding-bottom: 74px;
}
</style>
