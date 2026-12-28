<%@ page pageEncoding="UTF-8" %>
<template id="tpl-transfer">
<form data-action="transfer"><label>Recipient username<input name="recipient" maxlength="24" required placeholder="Enter username" autocomplete="off"></label><label>Amount (₹)<input name="amount" type="number" step=".01" min=".01" max="99999999.99" required placeholder="0.00"></label><label>Note (optional)<input name="memo" maxlength="90" placeholder="What is this for?"></label><button class="primary">Review transfer</button></form>
</template>
