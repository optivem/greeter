import type { Messages } from '../../messages';
import type { common as en } from '../en/common';

export const common: Messages<typeof en> = {
  header: {
    freeShipping: 'Бесплатна достава преко 1.000 $',
    returns: 'Повраћај у року од 30 дана',
    demoStore: 'Демо продавница',
    language: 'Језик',
    searchCategory: 'Категорија претраге',
    allCategories: 'Све',
    searchPlaceholder: 'Шта тражите?',
    searchProducts: 'Претрага производа',
    search: 'Претражи',
    cartItemCount: 'Број артикала у корпи',
    cart: 'Корпа',
    storeNavigation: 'Навигација продавнице',
    allProducts: 'Сви производи',
    quickOrder: 'Брза поруџбина',
    allOrders: 'Све поруџбине',
    myOrders: 'Моје поруџбине',
    admin: 'Администрација',
  },
  accountNav: {
    account: 'Мој налог',
    allOrders: 'Све поруџбине',
    coupons: 'Купони',
    profileAddress: 'Профил и адреса',
    quickOrder: 'Брза поруџбина',
  },
  categoryMenu: {
    categories: 'Категорије',
    allProducts: 'Сви производи',
  },
  checkoutProgress: {
    label: 'Напредак куповине',
    cart: 'Корпа',
    checkout: 'Плаћање',
    confirmation: 'Потврда',
  },
  breadcrumb: {
    label: 'путања навигације',
  },
  states: {
    loading: 'Учитавање...',
    noData: 'Нема доступних података',
    error: 'Грешка:',
    tryAgain: 'Покушајте поново',
    slowLoadingHintLabel: 'Напомена о спором учитавању',
  },
  errorBoundary: {
    title: 'Нешто је пошло по злу',
    body: 'Жао нам је, догодило се нешто неочекивано. Грешка је евидентирана.',
    details: 'Детаљи грешке:',
    tryAgain: 'Покушајте поново',
    goHome: 'На почетну страницу',
  },
  footer: {
    shop: 'Продавница',
    allProducts: 'Сви производи',
    help: 'Помоћ',
    shipping: 'Достава',
    returns: 'Повраћај',
    contact: 'Контакт',
    tagline: '© Валентина Јемуовић, Optivem',
  },
  wishlist: {
    save: 'Сачувајте производ {{title}} на листу жеља',
  },
  messages: {
    slowLoadingHint:
      'Ово је демо сајт: његови сервери спавају када су неактивни, па прво учитавање може трајати и до минут док се не пробуде.',
  },
  errors: {
    network: 'Грешка мреже: {{message}}',
    unexpectedResponse: 'Неочекиван одговор сервера. (Статус: {{status}})',
    unexpected: 'Дошло је до неочекиване грешке. (Статус: {{status}})',
  },
};
