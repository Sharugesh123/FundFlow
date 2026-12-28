<%@ page pageEncoding="UTF-8" %>
<template id="tpl-register">
<form data-action="register"><p>New accounts start with ₹1,000 in practice funds.</p><label>Name<input name="name" maxlength="60" required></label><label>Username<input name="username" pattern="[a-zA-Z][a-zA-Z0-9_]{2,23}" required autocomplete="username"></label><label>Practice password<input name="password" type="password" minlength="10" maxlength="128" placeholder="At least 10 characters" required autocomplete="new-password"></label><button class="primary">Create account</button></form>
</template>
