"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
// frontend/src/index.ts
fetch('http://localhost:8080/api/users/1001')
    .then(res => res.json())
    .then(user => {
    document.getElementById('user').innerText = JSON.stringify(user, null, 2);
});
//# sourceMappingURL=index2.js.map