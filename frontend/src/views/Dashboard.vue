
<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import apiClient from '@/api/http'
import Sidebar from './Sidebar.vue'

type TransactionType = 'INCOME' | 'EXPENSE'
type DashboardPeriod = 'WEEK' | 'MONTH' | 'YEAR'

interface Category {
    id: number
    name: string
    type: TransactionType
}

interface Transaction {
    id: number
    type: TransactionType
    amount: number
    currency: string
    description: string | null
    occurredAt: string
    categoryId: number | null
    categoryName: string | null
}

interface CategorySummary {
    categoryName: string
    amount: number
    percentage: number
}

interface DashboardSummary {
    totalIncome: number
    totalExpenses: number
    balance: number
    savingsRate: number
    incomeByCategory: CategorySummary[]
    expensesByCategory: CategorySummary[]
}

const authStore = useAuthStore()
const router = useRouter()

const displayName = computed(() => authStore.user?.username || 'there')

const period = ref<DashboardPeriod>('MONTH')
const summary = ref<DashboardSummary | null>(null)
const transactions = ref<Transaction[]>([])
const categories = ref<Category[]>([])

const loading = ref(false)
const submitting = ref(false)
const errorMessage = ref('')
const transactionError = ref('')
const showModal = ref(false)

const form = reactive({
    type: 'EXPENSE' as TransactionType,
    amount: '',
    description: '',
    categoryId: '',
    occurredAt: getLocalDateTime()
})

function getLocalDateTime() {
    const now = new Date()
    const offset = now.getTimezoneOffset() * 60000
    return new Date(now.getTime() - offset).toISOString().slice(0, 16)
}

const filteredCategories = computed(() =>
    categories.value.filter(category => category.type === form.type)
)

const recentTransactions = computed(() =>
    transactions.value.slice(0, 5)
)

function logout() {
    authStore.logout()
    router.push('/login')
}

function goTo(path: string) {
    router.push(path)
}

function formatCurrency(amount: number, currency = 'EUR') {
    return new Intl.NumberFormat('en-DE', {
        style: 'currency',
        currency
    }).format(amount)
}

function formatDate(date: string) {
    return new Intl.DateTimeFormat('en-DE', {
        day: '2-digit',
        month: 'short',
        year: 'numeric'
    }).format(new Date(date))
}

function getTransactionAmount(transaction: Transaction) {
    return transaction.type === 'INCOME'
        ? transaction.amount
        : -transaction.amount
}

function getErrorMessage(error: any, fallback: string) {
    return error?.response?.data?.message || fallback
}

async function loadDashboard() {
    loading.value = true
    errorMessage.value = ''

    try {
        const [summaryResponse, transactionResponse] = await Promise.all([
            apiClient.get<DashboardSummary>('/dashboard/summary', {
                params: { period: period.value }
            }),
            apiClient.get<Transaction[]>('/transactions/personal')
        ])

        summary.value = summaryResponse.data
        transactions.value = transactionResponse.data
            .sort((a, b) =>
                new Date(b.occurredAt).getTime() -
                new Date(a.occurredAt).getTime()
            )
    } catch (error) {
        errorMessage.value = getErrorMessage(
            error,
            'Failed to load dashboard data.'
        )
    } finally {
        loading.value = false
    }
}

async function loadCategories() {
    try {
        const [systemResponse, userResponse] = await Promise.all([
            apiClient.get<Category[]>('/categories/system'),
            apiClient.get<Category[]>('/categories/mine')
        ])

        categories.value = [
            ...systemResponse.data,
            ...userResponse.data
        ]
    } catch (error) {
        transactionError.value = getErrorMessage(
            error,
            'Failed to load categories.'
        )
    }
}

watch(period, () => {
    loadDashboard()
})

function openTransactionModal() {
    transactionError.value = ''
    form.type = 'EXPENSE'
    form.amount = ''
    form.description = ''
    form.categoryId = ''
    form.occurredAt = getLocalDateTime()
    showModal.value = true
    loadCategories()
}

function closeTransactionModal() {
    if (!submitting.value) {
        showModal.value = false
    }
}

async function addTransaction() {
    transactionError.value = ''

    const amount = Number(form.amount)

    if (!Number.isFinite(amount) || amount <= 0) {
        transactionError.value = 'Please enter a valid amount.'
        return
    }

    if (!form.occurredAt) {
        transactionError.value = 'Please select a transaction date.'
        return
    }

    submitting.value = true

    try {
        await apiClient.post('/transactions/personal', {
            type: form.type,
            amount,
            currency: 'EUR',
            description: form.description.trim() || null,
            occurredAt: new Date(form.occurredAt).toISOString(),
            categoryId: form.categoryId
                ? Number(form.categoryId)
                : null
        })

        showModal.value = false
        await loadDashboard()
    } catch (error) {
        transactionError.value = getErrorMessage(
            error,
            'Failed to create transaction.'
        )
    } finally {
        submitting.value = false
    }
}

onMounted(() => {
    loadDashboard()
})
</script>

<template>
    <div class="dashboard">
        <Sidebar />

        <main class="main-content">
            <header class="topbar">
                <div>
                    <h1>Dashboard</h1>
                    <p>Your financial overview</p>
                </div>

                <div class="user-info">
                    {{ displayName }}
                </div>
            </header>

            <section class="welcome">
                <div>
                    <h2>Hi, {{ displayName }}!</h2>
                    <p>Here's what's happening with your finances.</p>
                </div>

                <button class="add-button" @click="openTransactionModal">
                    + Add Transaction
                </button>
            </section>

            <div class="period-selector">
                <button
                    v-for="option in [
                        { label: 'This Week', value: 'WEEK' },
                        { label: 'This Month', value: 'MONTH' },
                        { label: 'This Year', value: 'YEAR' }
                    ]"
                    :key="option.value"
                    :class="{ selected: period === option.value }"
                    @click="period = option.value as DashboardPeriod"
                >
                    {{ option.label }}
                </button>
            </div>

            <p v-if="errorMessage" class="error-message">
                {{ errorMessage }}
            </p>

            <div v-if="loading" class="loading-state">
                Loading dashboard...
            </div>

            <template v-else-if="summary">
                <section class="summary-grid">
                    <div class="summary-card">
                        <p>Total Income</p>
                        <h2 class="income">
                            {{ formatCurrency(summary.totalIncome) }}
                        </h2>
                    </div>

                    <div class="summary-card">
                        <p>Total Expenses</p>
                        <h2 class="expense">
                            {{ formatCurrency(summary.totalExpenses) }}
                        </h2>
                    </div>

                    <div class="summary-card">
                        <p>Balance</p>
                        <h2 :class="summary.balance >= 0 ? 'income' : 'expense'">
                            {{ formatCurrency(summary.balance) }}
                        </h2>
                    </div>

                    <div class="summary-card">
                        <p>Savings Rate</p>
                        <h2 :class="summary.savingsRate >= 0 ? 'income' : 'expense'">
                            {{ summary.savingsRate.toFixed(1) }}%
                        </h2>
                    </div>
                </section>

                <section class="content-grid">
                    <div class="panel">
                        <div class="panel-header">
                            <h3>Recent Transactions</h3>
                            <button @click="goTo('/transactions')">
                                View all
                            </button>
                        </div>

                        <div
                            v-for="transaction in recentTransactions"
                            :key="transaction.id"
                            class="transaction-row"
                        >
                            <div class="transaction-info">
                                <strong>
                                    {{ transaction.description || 'Untitled transaction' }}
                                </strong>
                                <p>
                                    {{ transaction.categoryName || 'Uncategorized' }}
                                    · {{ formatDate(transaction.occurredAt) }}
                                </p>
                            </div>

                            <span
                                :class="transaction.type === 'INCOME' ? 'income' : 'expense'"
                            >
                                {{ formatCurrency(
                                    getTransactionAmount(transaction),
                                    transaction.currency
                                ) }}
                            </span>
                        </div>

                        <p
                            v-if="recentTransactions.length === 0"
                            class="empty-state"
                        >
                            No transactions yet. Add your first transaction!
                        </p>
                    </div>

                    <div class="panel category-panel">
                        <h3>Income by Category</h3>

                        <div
                            v-for="item in summary.incomeByCategory"
                            :key="item.categoryName"
                            class="category-row"
                        >
                            <div class="category-info">
                                <span>{{ item.categoryName }}</span>
                                <strong>{{ formatCurrency(item.amount) }}</strong>
                            </div>
                            <div class="progress-track">
                                <div
                                    class="progress-bar income-bar"
                                    :style="{ width: `${item.percentage}%` }"
                                ></div>
                            </div>
                        </div>

                        <p
                            v-if="summary.incomeByCategory.length === 0"
                            class="empty-state"
                        >
                            No income in this period.
                        </p>

                        <div class="category-divider"></div>

                        <h3>Expenses by Category</h3>

                        <div
                            v-for="item in summary.expensesByCategory"
                            :key="item.categoryName"
                            class="category-row"
                        >
                            <div class="category-info">
                                <span>{{ item.categoryName }}</span>
                                <strong>{{ formatCurrency(item.amount) }}</strong>
                            </div>
                            <div class="progress-track">
                                <div
                                    class="progress-bar expense-bar"
                                    :style="{ width: `${item.percentage}%` }"
                                ></div>
                            </div>
                        </div>

                        <p
                            v-if="summary.expensesByCategory.length === 0"
                            class="empty-state"
                        >
                            No expenses in this period.
                        </p>
                    </div>
                </section>
            </template>
        </main>

        <!-- Add Transaction Modal -->
        <div
            v-if="showModal"
            class="modal-overlay"
            @click.self="closeTransactionModal"
        >
            <div class="modal">
                <div class="modal-header">
                    <h2>Add Transaction</h2>
                    <button
                        class="close-button"
                        @click="closeTransactionModal"
                    >
                        ×
                    </button>
                </div>

                <div class="type-selector">
                    <button
                        :class="{ active: form.type === 'EXPENSE' }"
                        @click="form.type = 'EXPENSE'; form.categoryId = ''"
                    >
                        Expense
                    </button>
                    <button
                        :class="{ active: form.type === 'INCOME' }"
                        @click="form.type = 'INCOME'; form.categoryId = ''"
                    >
                        Income
                    </button>
                </div>

                <form @submit.prevent="addTransaction">
                    <label for="amount">Amount (€)</label>
                    <input
                        id="amount"
                        v-model="form.amount"
                        type="number"
                        min="0.01"
                        step="0.01"
                        placeholder="0.00"
                        required
                    />

                    <label for="description">Description</label>
                    <input
                        id="description"
                        v-model="form.description"
                        type="text"
                        maxlength="255"
                        placeholder="e.g. Monthly salary"
                    />

                    <label for="category">Category</label>
                    <select id="category" v-model="form.categoryId">
                        <option value="">Uncategorized</option>
                        <option
                            v-for="category in filteredCategories"
                            :key="category.id"
                            :value="String(category.id)"
                        >
                            {{ category.name }}
                        </option>
                    </select>

                    <label for="occurredAt">Date</label>
                    <input
                        id="occurredAt"
                        v-model="form.occurredAt"
                        type="datetime-local"
                        required
                    />

                    <p v-if="transactionError" class="error-message">
                        {{ transactionError }}
                    </p>

                    <div class="modal-actions">
                        <button
                            type="button"
                            class="cancel-button"
                            @click="closeTransactionModal"
                            :disabled="submitting"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            class="submit-button"
                            :disabled="submitting"
                        >
                            {{ submitting ? 'Saving...' : 'Save Transaction' }}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</template>

<style scoped>
* {
    box-sizing: border-box;
}

.dashboard {
    width: 100%;
    min-height: 100vh;
    display: flex;
    background: #f7f8fc;
    color: #202938;
    font-family: Inter, Arial, sans-serif;
}


.main-content {
    flex: 1;
    min-width: 0;
    padding: 40px 48px;
}

.topbar,
.panel-header,
.welcome,
.category-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.topbar h1 {
    margin: 0;
    font-size: 30px;
    font-weight: 700;
    letter-spacing: -0.8px;
}

.topbar p,
.welcome p {
    color: #8992a2;
    font-size: 14px;
    margin-top: 9px;
}

.user-info {
    background: #fff;
    padding: 11px 20px;
    border: 1px solid #edf0f5;
    border-radius: 25px;
    font-size: 14px;
    font-weight: 600;
    color: #46536a;
}

.welcome {
    margin: 42px 0 24px;
    gap: 20px;
}

.welcome h2 {
    font-size: 23px;
    font-weight: 650;
    margin: 0 0 8px;
}

.welcome p {
    margin: 0;
}

.add-button,
.submit-button {
    background: #2563eb;
    color: white;
    border: none;
    border-radius: 9px;
    padding: 12px 18px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    white-space: nowrap;
}

.add-button:hover,
.submit-button:hover {
    background: #1d4ed8;
}

.period-selector {
    display: flex;
    gap: 8px;
    margin-bottom: 22px;
}

.period-selector button {
    border: 1px solid #e5e9f1;
    border-radius: 8px;
    background: white;
    padding: 9px 16px;
    color: #667085;
    cursor: pointer;
    font-size: 13px;
}

.period-selector button.selected {
    background: #eff5ff;
    border-color: #b9d1ff;
    color: #2563eb;
    font-weight: 600;
}

.summary-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 20px;
    width: 100%;
}

.summary-card,
.panel {
    min-width: 0;
    background: white;
    border-radius: 13px;
    border: 1px solid #edf0f5;
    box-shadow: 0 2px 8px rgba(30, 50, 90, 0.025);
}

.summary-card {
    padding: 25px 22px;
}

.summary-card p {
    color: #8992a2;
    font-size: 13px;
    font-weight: 500;
    margin: 0 0 18px;
}

.summary-card h2 {
    font-size: clamp(18px, 1.7vw, 25px);
    font-weight: 700;
    letter-spacing: -0.7px;
    margin: 0;
    white-space: nowrap;
}

.income {
    color: #16a36a;
}

.expense {
    color: #dc5252;
}

.content-grid {
    display: grid;
    grid-template-columns: minmax(0, 1.15fr) minmax(0, 1fr);
    gap: 24px;
    margin-top: 28px;
}

.panel {
    padding: 26px;
}

.panel-header {
    margin-bottom: 20px;
    gap: 12px;
}

.panel h3,
.panel-header h3 {
    font-size: 17px;
    font-weight: 650;
    margin: 0;
}

.panel-header button {
    background: none;
    border: none;
    color: #2563eb;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.transaction-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    padding: 18px 0;
    border-top: 1px solid #f0f2f6;
}

.transaction-info {
    min-width: 0;
}

.transaction-row strong {
    font-size: 14px;
    font-weight: 600;
    overflow-wrap: anywhere;
}

.transaction-row p {
    color: #8992a2;
    font-size: 12px;
    margin: 6px 0 0;
}

.transaction-row > span {
    font-size: 14px;
    font-weight: 600;
    white-space: nowrap;
}

.category-panel h3 {
    margin-bottom: 18px;
}

.category-row {
    margin-bottom: 16px;
}

.category-info {
    gap: 12px;
    font-size: 13px;
    margin-bottom: 8px;
}

.category-info span {
    color: #596579;
}

.category-info strong {
    white-space: nowrap;
}

.progress-track {
    height: 7px;
    width: 100%;
    background: #f0f2f6;
    border-radius: 10px;
    overflow: hidden;
}

.progress-bar {
    height: 100%;
    border-radius: 10px;
}

.income-bar {
    background: #16a36a;
}

.expense-bar {
    background: #dc5252;
}

.category-divider {
    border-top: 1px solid #edf0f5;
    margin: 24px 0;
}

.empty-state,
.loading-state {
    color: #8992a2;
    font-size: 13px;
    padding: 18px 0;
}

.error-message {
    color: #dc5252;
    font-size: 13px;
    margin: 10px 0;
}

.loading-state {
    padding: 35px 0;
}

/* Modal */
.modal-overlay {
    position: fixed;
    inset: 0;
    z-index: 1000;
    background: rgba(25, 35, 55, 0.45);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
}

.modal {
    width: 100%;
    max-width: 480px;
    max-height: 90vh;
    overflow-y: auto;
    background: white;
    border-radius: 16px;
    padding: 28px;
    box-shadow: 0 15px 50px rgba(20, 30, 50, 0.18);
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 22px;
}

.modal-header h2 {
    margin: 0;
    font-size: 21px;
}

.close-button {
    border: none;
    background: transparent;
    color: #8992a2;
    font-size: 27px;
    cursor: pointer;
}

.type-selector {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    background: #f3f5f9;
    padding: 5px;
    border-radius: 9px;
    margin-bottom: 22px;
}

.type-selector button {
    border: none;
    background: transparent;
    padding: 10px;
    border-radius: 7px;
    color: #667085;
    cursor: pointer;
    font-weight: 600;
}

.type-selector button.active {
    background: white;
    color: #2563eb;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.modal form {
    display: flex;
    flex-direction: column;
}

.modal label {
    font-size: 13px;
    font-weight: 600;
    color: #46536a;
    margin: 14px 0 7px;
}

.modal input,
.modal select {
    width: 100%;
    padding: 11px 12px;
    border: 1px solid #dfe4ec;
    border-radius: 8px;
    background: white;
    font-size: 14px;
    color: #202938;
    outline: none;
}

.modal input:focus,
.modal select:focus {
    border-color: #2563eb;
    box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 25px;
}

.cancel-button {
    border: 1px solid #dfe4ec;
    background: white;
    color: #596579;
    border-radius: 8px;
    padding: 11px 16px;
    cursor: pointer;
}

.submit-button:disabled,
.cancel-button:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

@media (max-width: 1200px) {
    .sidebar {
        width: 220px;
        min-width: 220px;
    }

    .main-content {
        padding: 32px 25px;
    }

    .summary-grid {
        gap: 13px;
    }

    .summary-card {
        padding: 20px 15px;
    }

    .panel {
        padding: 20px;
    }
}

@media (max-width: 900px) {
    .summary-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .content-grid {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 650px) {
    .dashboard {
        flex-direction: column;
    }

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

    .main-content {
        padding: 24px 18px;
    }

    .welcome {
        align-items: flex-start;
        flex-direction: column;
    }

    .summary-grid {
        gap: 12px;
    }

    .summary-card {
        padding: 18px 14px;
    }

    .summary-card h2 {
        font-size: 18px;
    }

    .panel {
        padding: 18px;
    }
}

@media (max-width: 380px) {
    .summary-grid {
        grid-template-columns: 1fr;
    }

    .period-selector button {
        padding: 9px 10px;
    }
}
</style>
