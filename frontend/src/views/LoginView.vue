
<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

// Form data
const email = ref('')
const password = ref('')

// UI state
const errorMessage = ref('')
const isLoading = ref(false)

async function login() {
    errorMessage.value = ''

    // Frontend validation
    if (!email.value.trim() || !password.value) {
        errorMessage.value = 'Please enter your email and password.'
        return
    }

    isLoading.value = true

    try {
        // Call Pinia Auth Store
        await authStore.login({
            email: email.value.trim(),
            password: password.value
        })

        // Redirect to Dashboard
        await router.push('/dashboard')

    } catch (err) {
        if (axios.isAxiosError(err)) {
            errorMessage.value =
                err.response?.data?.message ||
                'Login failed. Please check your email or password.'
        } else {
            errorMessage.value = 'An unexpected error occurred.'
        }

    } finally {
        isLoading.value = false
    }
}
</script>

<template>
    <div class="login-page">

        <!-- Left Side: Branding -->
        <section class="brand-section">
            <div class="brand-content">
                <h1 class="brand-logo">
                    SmartBudget<span>.</span>
                </h1>

                <div class="brand-message">
                    <h2>Manage your money.<br />Simplify your life.</h2>

                    <p>
                        Keep track of your income, expenses and shared
                        projects — all in one place.
                    </p>
                </div>

                <div class="brand-footer">
                    Personal Finance & Shared Expense Management
                </div>
            </div>
        </section>

        <!-- Right Side: Login Form -->
        <section class="form-section">

            <div class="login-card">

                <div class="mobile-logo">
                    SmartBudget<span>.</span>
                </div>

                <div class="form-heading">
                    <h2>Welcome back!</h2>
                    <p>Please enter your details to sign in.</p>
                </div>

                <form @submit.prevent="login">

                    <!-- Email -->
                    <div class="form-group">
                        <label for="email">Email address</label>

                        <input
                            id="email"
                            v-model="email"
                            type="email"
                            placeholder="name@example.com"
                            autocomplete="email"
                            required
                            :disabled="isLoading"
                        />
                    </div>

                    <!-- Password -->
                    <div class="form-group">
                        <div class="password-label">
                            <label for="password">Password</label>
                        </div>

                        <input
                            id="password"
                            v-model="password"
                            type="password"
                            placeholder="Enter your password"
                            autocomplete="current-password"
                            required
                            :disabled="isLoading"
                        />
                    </div>

                    <!-- Error Message -->
                    <div
                        v-if="errorMessage"
                        class="error-message"
                        role="alert"
                    >
                        <span>⚠</span>
                        {{ errorMessage }}
                    </div>

                    <!-- Login Button -->
                    <button
                        type="submit"
                        class="login-button"
                        :disabled="isLoading"
                    >
                        {{ isLoading ? 'Signing in...' : 'Sign in' }}
                    </button>

                </form>

                <!-- Register Link -->
                <div class="register-link">
                    Don't have an account?
                    <RouterLink to="/register">
                        Create an account
                    </RouterLink>
                </div>

            </div>

            <div class="page-footer">
                © 2026 SmartBudget. All rights reserved.
            </div>

        </section>
    </div>
</template>

<style scoped>
* {
    box-sizing: border-box;
}

.login-page {
    min-height: 100vh;
    display: grid;
    grid-template-columns: 1fr 1fr;
    background: #ffffff;
    color: #202938;
    font-family: Inter, Arial, sans-serif;
}

/* Branding Section */

.brand-section {
    background: #172554;
    color: white;
    padding: 55px;
    display: flex;
    align-items: center;
}

.brand-content {
    width: 100%;
    max-width: 520px;
    margin: 0 auto;
    min-height: 75vh;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.brand-logo {
    font-size: 30px;
    font-weight: 750;
    letter-spacing: -1px;
    margin: 0;
}

.brand-logo span,
.mobile-logo span {
    color: #60a5fa;
}

.brand-message h2 {
    font-size: clamp(32px, 3.5vw, 48px);
    line-height: 1.2;
    letter-spacing: -1.5px;
    margin-bottom: 22px;
}

.brand-message p {
    color: #cbd5e1;
    font-size: 16px;
    line-height: 1.8;
    max-width: 420px;
}

.brand-footer {
    color: #94a3b8;
    font-size: 12px;
}

/* Form Section */

.form-section {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    padding: 40px;
    position: relative;
}

.login-card {
    width: 100%;
    max-width: 420px;
}

.mobile-logo {
    display: none;
    font-size: 25px;
    font-weight: 750;
    color: #172554;
    margin-bottom: 50px;
}

.form-heading {
    margin-bottom: 35px;
}

.form-heading h2 {
    font-size: 30px;
    letter-spacing: -0.8px;
    margin: 0 0 10px;
}

.form-heading p {
    color: #7b8494;
    font-size: 14px;
}

/* Form Inputs */

.form-group {
    margin-bottom: 22px;
}

.form-group label {
    display: block;
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 9px;
}

.form-group input {
    width: 100%;
    height: 48px;
    padding: 0 14px;
    border: 1px solid #dce1e9;
    border-radius: 7px;
    font-size: 14px;
    outline: none;
    transition: border-color 0.2s, box-shadow 0.2s;
}

.form-group input:focus {
    border-color: #2563eb;
    box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.form-group input:disabled {
    background: #f3f4f6;
}

/* Error Message */

.error-message {
    display: flex;
    align-items: center;
    gap: 9px;
    background: #fef2f2;
    border: 1px solid #fecaca;
    color: #b91c1c;
    padding: 12px;
    border-radius: 7px;
    font-size: 13px;
    margin-bottom: 18px;
}

/* Login Button */

.login-button {
    width: 100%;
    height: 48px;
    border: none;
    border-radius: 7px;
    background: #2563eb;
    color: white;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: background 0.2s;
}

.login-button:hover:not(:disabled) {
    background: #1d4ed8;
}

.login-button:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

/* Register Link */

.register-link {
    text-align: center;
    margin-top: 27px;
    font-size: 13px;
    color: #7b8494;
}

.register-link a {
    color: #2563eb;
    font-weight: 600;
    text-decoration: none;
    margin-left: 4px;
}

.register-link a:hover {
    text-decoration: underline;
}

/* Footer */

.page-footer {
    position: absolute;
    bottom: 20px;
    color: #9ca3af;
    font-size: 11px;
}

/* Responsive */

@media (max-width: 850px) {
    .login-page {
        grid-template-columns: 1fr;
    }

    .brand-section {
        display: none;
    }

    .form-section {
        min-height: 100vh;
        padding: 30px 24px;
    }

    .mobile-logo {
        display: block;
    }

    .page-footer {
        position: static;
        margin-top: 50px;
    }
}

@media (max-width: 480px) {
    .form-heading h2 {
        font-size: 26px;
    }

    .login-card {
        max-width: 100%;
    }
}
</style>
