
<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'
import { useRouter, useRoute } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()

const navigationItems = [
    {
        name: 'Dashboard',
        path: '/dashboard'
    },
    {
        name: 'Projects',
        path: '/projects'
    },
    // {
    //     name: 'Transactions',
    //     path: '/transactions'
    // },
    // {
    //     name: 'Settlements',
    //     path: '/settlements'
    // }
]

function isActive(path: string) {
    return route.path === path
}

function goTo(path: string) {
    router.push(path)
}

function logout() {
    authStore.logout()
    router.push('/login')
}
</script>

<template>
    <aside class="sidebar">
        <h2 class="logo">SmartBudget</h2>

        <nav>
            <button
                v-for="item in navigationItems"
                :key="item.path"
                class="nav-item"
                :class="{ active: isActive(item.path) }"
                @click="goTo(item.path)"
            >
                {{ item.name }}
            </button>
        </nav>

        <button class="logout-button" @click="logout">
            Logout
        </button>
    </aside>
</template>

<style scoped>
.sidebar {
    width: 250px;
    min-width: 250px;
    flex-shrink: 0;
    min-height: 100vh;
    background: #ffffff;
    padding: 32px 22px;
    display: flex;
    flex-direction: column;
    border-right: 1px solid #edf0f5;
}

.logo {
    color: #2563eb;
    font-size: 25px;
    font-weight: 750;
    letter-spacing: -0.8px;
    margin: 0 0 48px;
}

.sidebar nav {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.nav-item,
.logout-button {
    width: 100%;
    padding: 13px 15px;
    text-align: left;
    border: none;
    border-radius: 9px;
    background: transparent;
    cursor: pointer;
    font-size: 14px;
    font-weight: 500;
    color: #596579;
    transition: all 0.2s ease;
}

.nav-item:hover,
.nav-item.active {
    background: #eff5ff;
    color: #2563eb;
}

.logout-button {
    margin-top: auto;
    color: #dc5252;
}

.logout-button:hover {
    background: #fff1f1;
}

@media (max-width: 1200px) {
    .sidebar {
        width: 220px;
        min-width: 220px;
    }
}

@media (max-width: 650px) {
    .sidebar {
        width: 100%;
        min-width: 0;
        min-height: auto;
        padding: 18px 20px;
        border-right: none;
        border-bottom: 1px solid #edf0f5;
    }

    .logo {
        margin-bottom: 18px;
        font-size: 22px;
    }

    .sidebar nav {
        flex-direction: row;
        flex-wrap: wrap;
        gap: 5px;
    }

    .nav-item {
        width: auto;
        padding: 10px 12px;
    }

    .logout-button {
        margin-top: 12px;
    }
}
</style>
