
<script setup lang="ts">
</script>

<template>
    <div id="app">
        <RouterView />
    </div>
</template>

<style>
/* Global styles */

* {
    box-sizing: border-box;
}

html,
body,
#app {
    min-height: 100%;
    margin: 0;
}

body {
    font-family: Inter, Arial, sans-serif;
    background-color: #f7f8fa;
    color: #202938;
}

button,
input,
textarea,
select {
    font: inherit;
}

button {
    cursor: pointer;
}

a {
    text-decoration: none;
}
</style>
