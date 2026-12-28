<%@ page pageEncoding="UTF-8" %>
<template id="tpl-login">
<section class="entry">
 <div class="intro-panel"><div class="brand"><span class="mark"><i></i><i></i><i></i></span>FundFlow</div>
 <div><span class="kicker">Banking Simulator</span><h1>Track every transfer.</h1><p>Send practice funds, review the latest payments and check the balance after every transaction.</p></div>
 <svg class="ribbon" viewBox="0 0 480 240" fill="none" preserveAspectRatio="none" stroke="currentColor" aria-hidden="true"><path d="M-20 215 Q110 30 236 150 T560 18"/><path d="M-20 213 Q110 34 236 152 T560 24"/><path d="M-20 211 Q110 38 236 154 T560 30"/><path d="M-20 209 Q110 42 236 156 T560 36"/><path d="M-20 207 Q110 46 236 158 T560 42"/><path d="M-20 205 Q110 50 236 160 T560 48"/><path d="M-20 203 Q110 54 236 162 T560 54"/><path d="M-20 201 Q110 58 236 164 T560 60"/><path d="M-20 199 Q110 62 236 166 T560 66"/><path d="M-20 197 Q110 66 236 168 T560 72"/><path d="M-20 195 Q110 70 236 170 T560 78"/><path d="M-20 193 Q110 74 236 172 T560 84"/><path d="M-20 191 Q110 78 236 174 T560 90"/><path d="M-20 189 Q110 82 236 176 T560 96"/><path d="M-20 187 Q110 86 236 178 T560 102"/><path d="M-20 185 Q110 90 236 180 T560 108"/></svg>
 <div class="sample-line"><svg class="ico"><use href="#i-shield-check"/></svg>Simulated funds only</div>
 </div>
 <section class="signin">
 <h2>Sign in</h2>
 <form data-action="login" method="post">
 <label>Username<input name="username" required maxlength="24" autocapitalize="none" autocomplete="username"></label>
 <label>Password<input name="password" type="password" required maxlength="128" autocomplete="current-password"></label>
 <button class="primary">Sign in</button>
 </form><div class="error" role="alert"></div><button class="link" data-new="register">Create a practice account</button>
 <div class="or">or</div>
 <button class="secondary" data-visitor>View sample statement</button>
 <small>Read-only demo · No account needed</small>
 </section></section></template>