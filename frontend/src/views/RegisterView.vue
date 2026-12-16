
<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

// Form data
const username = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')

// UI state
const errorMessage = ref('')
const successMessage = ref('')
const isLoading = ref(false)

async function register() {
    errorMessage.value = ''
    successMessage.value = ''

    // Check password confirmation
    if (password.value !== confirmPassword.value) {
        errorMessage.value = 'Passwords do not match.'
        return
    }

    isLoading.value = true

    try {
        await authStore.register({
            username: username.value,
            email: email.value,
            password: password.value
        })

        successMessage.value = 'Registration successful! Redirecting to login...'

        // Redirect to login page
        setTimeout(() => {
            router.push('/login')
        }, 1500)

    } catch (err) {
        if (axios.isAxiosError(err)) {
            errorMessage.value =
                err.response?.data?.message ||
                'Registration failed. Please try again.'
        } else {
            errorMessage.value = 'An unexpected error occurred.'
        }

    } finally {
        isLoading.value = false
    }
}
</script>

<template>
    <div class="register-container">
        <div class="register-card">

            <h1>Create Account</h1>
            <p class="subtitle">Join SmartBudget and manage your finances.</p>

            <form @submit.prevent="register">

                <div class="form-group">
                    <label for="username">Username</label>
                    <input
                        id="username"
                        v-model="username"
                        type="text"
                        placeholder="Enter your username"
                        required
                    />
                </div>

                <div class="form-group">
                    <label for="email">Email</label>
                    <input
                        id="email"
                        v-model="email"
                        type="email"
                        placeholder="Enter your email"
                        required
                    />
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input
                        id="password"
                        v-model="password"
                        type="password"
                        placeholder="Enter your password"
                        required
                    />
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <input
                        id="confirmPassword"
                        v-model="confirmPassword"
                        type="password"
                        placeholder="Confirm your password"
                        required
                    />
                </div>

                <p v-if="errorMessage" class="error-message">
                    {{ errorMessage }}
                </p>

                <p v-if="successMessage" class="success-message">
                    {{ successMessage }}
                </p>

                <button
                    type="submit"
                    :disabled="isLoading"
                >
                    {{ isLoading ? 'Creating account...' : 'Register' }}
                </button>

            </form>

            <p class="login-link">
                Already have an account?
                <RouterLink to="/login">Login</RouterLink>
            </p>

        </div>
    </div>
</template>

<style scoped>
.register-container {
    min-height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    background: #f7f8fa;
    padding: 20px;
}

.register-card {
    width: 100%;
    max-width: 420px;
    background: white;
    padding: 35px;
    border-radius: 12px;
    border: 1px solid #e8eaf0;
}

h1 {
    margin-bottom: 8px;
    color: #252a34;
}

.subtitle {
    color: #858b98;
    margin-bottom: 28px;
}

.form-group {
    display: flex;
    flex-direction: column;
    margin-bottom: 18px;
}

label {
    margin-bottom: 7px;
    font-size: 14px;
    font-weight: 600;
}

input {
    padding: 12px;
    border: 1px solid #dfe3eb;
    border-radius: 7px;
    font-size: 14px;
    outline: none;
}

input:focus {
    border-color: #2563eb;
}

button {
    width: 100%;
    padding: 12px;
    margin-top: 10px;
    background: #2563eb;
    color: white;
    border: none;
    border-radius: 7px;
    font-size: 15px;
    cursor: pointer;
}

button:hover:not(:disabled) {
    background: #1d4ed8;
}

button:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.error-message {
    color: #dc2626;
    font-size: 13px;
}

.success-message {
    color: #16a36a;
    font-size: 13px;
}

.login-link {
    text-align: center;
    margin-top: 22px;
    font-size: 14px;
    color: #858b98;
}

.login-link a {
    color: #2563eb;
    text-decoration: none;
    font-weight: 600;
}
</style>
