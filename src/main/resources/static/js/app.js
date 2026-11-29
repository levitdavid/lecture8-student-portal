// Student Portal: небольшие улучшения интерфейса
document.addEventListener('DOMContentLoaded', function () {
    // Подтверждение опасных действий: <form data-confirm="Текст">
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // Клиентская валидация Bootstrap для форм с классом .needs-validation
    document.querySelectorAll('form.needs-validation').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });

    // Клик по демо-аккаунту подставляет логин и пароль
    document.querySelectorAll('[data-fill-email]').forEach(function (el) {
        el.addEventListener('click', function () {
            const email = document.getElementById('username');
            const password = document.getElementById('password');
            if (email && password) {
                email.value = el.getAttribute('data-fill-email');
                password.value = 'password';
                password.focus();
            }
        });
    });

    // Автоматически скрывать сообщения об успехе через 5 секунд
    document.querySelectorAll('.alert-success').forEach(function (alert) {
        setTimeout(function () {
            if (window.bootstrap) {
                bootstrap.Alert.getOrCreateInstance(alert).close();
            }
        }, 5000);
    });
});
