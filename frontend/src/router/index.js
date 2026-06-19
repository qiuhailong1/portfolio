import { createRouter, createWebHistory } from "vue-router"
import { useAuthStore } from "../stores/auth"

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue")
  },
  {
    path: "/",
    name: "Layout",
    component: () => import("../layout/Layout.vue"),
    children: [
      { path: "", redirect: "/resident" },
      // 住户
      { path: "/resident", name: "ResidentDashboard", component: () => import("../views/resident/Dashboard.vue") },
      { path: "/resident/houses", name: "ResidentHouses", component: () => import("../views/resident/Houses.vue") },
      { path: "/resident/repairs", name: "ResidentRepairs", component: () => import("../views/resident/Repairs.vue") },
      { path: "/resident/visitors", name: "ResidentVisitors", component: () => import("../views/resident/Visitors.vue") },
      { path: "/resident/announcements", name: "ResidentAnnouncements", component: () => import("../views/resident/Announcements.vue") },
      // { path: "/resident/chat", name: "ResidentChat", component: () => import("../views/resident/Chat.vue") },
      { path: "/resident/ai", name: "ResidentAiChat", component: () => import("../views/resident/AiChat.vue") },
      // 物业
      { path: "/property", name: "PropertyDashboard", component: () => import("../views/property/Dashboard.vue") },
      { path: "/property/repairs", name: "PropertyRepairs", component: () => import("../views/property/Repairs.vue") },
      { path: "/property/announcements", name: "PropertyAnnouncements", component: () => import("../views/property/Announcements.vue") },
      { path: "/property/visitors", name: "PropertyVisitors", component: () => import("../views/property/Visitors.vue") },
      // { path: "/property/chat", name: "PropertyChat", component: () => import("../views/property/Chat.vue") },
      { path: "/property/ai", name: "PropertyAiChat", component: () => import("../views/property/AiChat.vue") }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  if (to.path !== "/login" && !authStore.isAuthenticated) {
    next("/login")
  } else if (to.path === "/login" && authStore.isAuthenticated) {
    next(authStore.user?.role === "RESIDENT" ? "/resident" : "/property")
  } else {
    next()
  }
})

export default router