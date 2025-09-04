/**
 * Main Application JavaScript
 * Sistema de Inventario - Spring Boot & Thymeleaf
 */

// Global App Configuration
const AppConfig = {
    version: '1.0.0',
    debug: false,
    apiBaseUrl: '/api',
    dateFormat: 'DD/MM/YYYY',
    timeFormat: 'HH:mm',
    currencySymbol: '$',
    decimalPlaces: 2
};

// Utility Functions
const Utils = {
    // Format currency
    formatCurrency: function(amount) {
        if (isNaN(amount) || amount === null) amount = 0;
        return new Intl.NumberFormat('es-CO', {
            style: 'currency',
            currency: 'COP',
            minimumFractionDigits: 2
        }).format(amount);
    },

    // Format number with commas
    formatNumber: function(number) {
        if (isNaN(number) || number === null) number = 0;
        return new Intl.NumberFormat('es-CO').format(number);
    },

    // Format date
    formatDate: function(date) {
        if (!date) return '';
        const d = new Date(date);
        return d.toLocaleDateString('es-CO', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        });
    },

    // Format datetime
    formatDateTime: function(date) {
        if (!date) return '';
        const d = new Date(date);
        return d.toLocaleDateString('es-CO', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    },

    // Show loading spinner
    showLoading: function(element) {
        if (element) {
            const originalHTML = element.innerHTML;
            element.setAttribute('data-original-html', originalHTML);
            element.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Cargando...';
            element.disabled = true;
        }
    },

    // Hide loading spinner
    hideLoading: function(element) {
        if (element) {
            const originalHTML = element.getAttribute('data-original-html');
            if (originalHTML) {
                element.innerHTML = originalHTML;
                element.removeAttribute('data-original-html');
            }
            element.disabled = false;
        }
    },

    // Show success toast
    showSuccess: function(message) {
        this.showToast(message, 'success');
    },

    // Show error toast
    showError: function(message) {
        this.showToast(message, 'error');
    },

    // Show warning toast
    showWarning: function(message) {
        this.showToast(message, 'warning');
    },

    // Show info toast
    showInfo: function(message) {
        this.showToast(message, 'info');
    },

    // Generic toast function
    showToast: function(message, type = 'info') {
        const toastContainer = document.getElementById('toast-container');
        if (!toastContainer) {
            this.createToastContainer();
        }

        const toastId = 'toast-' + Date.now();
        const iconMap = {
            success: 'fas fa-check-circle',
            error: 'fas fa-exclamation-triangle',
            warning: 'fas fa-exclamation-triangle',
            info: 'fas fa-info-circle'
        };

        const colorMap = {
            success: 'text-success',
            error: 'text-danger',
            warning: 'text-warning',
            info: 'text-primary'
        };

        const toastHTML = `
            <div class="toast" id="${toastId}" role="alert" aria-live="assertive" aria-atomic="true">
                <div class="toast-header">
                    <i class="${iconMap[type]} ${colorMap[type]} me-2"></i>
                    <strong class="me-auto">Sistema de Inventario</strong>
                    <small class="text-muted">ahora</small>
                    <button type="button" class="btn-close" data-bs-dismiss="toast" aria-label="Close"></button>
                </div>
                <div class="toast-body">
                    ${message}
                </div>
            </div>
        `;

        document.getElementById('toast-container').insertAdjacentHTML('beforeend', toastHTML);

        const toast = new bootstrap.Toast(document.getElementById(toastId));
        toast.show();

        // Remove toast from DOM after it's hidden
        document.getElementById(toastId).addEventListener('hidden.bs.toast', function() {
            this.remove();
        });
    },

    // Create toast container if it doesn't exist
    createToastContainer: function() {
        const container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container position-fixed top-0 end-0 p-3';
        container.style.zIndex = '1055';
        document.body.appendChild(container);
    },

    // Validate email
    validateEmail: function(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    },

    // Validate phone number (Colombian format)
    validatePhone: function(phone) {
        const phoneRegex = /^[\+]?[0-9\s\-\(\)]{7,15}$/;
        return phoneRegex.test(phone);
    },

    // Validate required field
    validateRequired: function(value) {
        return value !== null && value !== undefined && value.toString().trim() !== '';
    },

    // Debounce function
    debounce: function(func, wait, immediate) {
        let timeout;
        return function executedFunction() {
            const context = this;
            const args = arguments;
            const later = function() {
                timeout = null;
                if (!immediate) func.apply(context, args);
            };
            const callNow = immediate && !timeout;
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
            if (callNow) func.apply(context, args);
        };
    }
};

// Form Validation Helper
const FormValidator = {
    // Validate form
    validateForm: function(formElement) {
        let isValid = true;
        const errors = [];

        // Get all required fields
        const requiredFields = formElement.querySelectorAll('[required]');

        requiredFields.forEach(field => {
            if (!Utils.validateRequired(field.value)) {
                this.showFieldError(field, 'Este campo es obligatorio');
                errors.push(field.name || field.id || 'Campo requerido');
                isValid = false;
            } else {
                this.hideFieldError(field);
            }
        });

        // Validate email fields
        const emailFields = formElement.querySelectorAll('input[type="email"]');
        emailFields.forEach(field => {
            if (field.value && !Utils.validateEmail(field.value)) {
                this.showFieldError(field, 'Por favor, ingrese un email válido');
                errors.push('Email inválido');
                isValid = false;
            }
        });

        // Validate phone fields
        const phoneFields = formElement.querySelectorAll('input[type="tel"], input[data-type="phone"]');
        phoneFields.forEach(field => {
            if (field.value && !Utils.validatePhone(field.value)) {
                this.showFieldError(field, 'Por favor, ingrese un teléfono válido');
                errors.push('Teléfono inválido');
                isValid = false;
            }
        });

        return { isValid, errors };
    },

    // Show field error
    showFieldError: function(field, message) {
        field.classList.add('is-invalid');

        let errorElement = field.parentNode.querySelector('.invalid-feedback');
        if (!errorElement) {
            errorElement = document.createElement('div');
            errorElement.className = 'invalid-feedback';
            field.parentNode.appendChild(errorElement);
        }

        errorElement.textContent = message;
    },

    // Hide field error
    hideFieldError: function(field) {
        field.classList.remove('is-invalid');
        const errorElement = field.parentNode.querySelector('.invalid-feedback');
        if (errorElement) {
            errorElement.remove();
        }
    }
};

// DataTable Configuration Helper
const DataTableConfig = {
    // Default Spanish configuration
    spanish: {
        "sProcessing": "Procesando...",
        "sLengthMenu": "Mostrar _MENU_ registros",
        "sZeroRecords": "No se encontraron resultados",
        "sEmptyTable": "Ningún dato disponible en esta tabla",
        "sInfo": "Mostrando registros del _START_ al _END_ de un total de _TOTAL_ registros",
        "sInfoEmpty": "Mostrando registros del 0 al 0 de un total de 0 registros",
        "sInfoFiltered": "(filtrado de un total de _MAX_ registros)",
        "sInfoPostFix": "",
        "sSearch": "Buscar:",
        "sUrl": "",
        "sInfoThousands": ",",
        "sLoadingRecords": "Cargando...",
        "oPaginate": {
            "sFirst": "Primero",
            "sLast": "Último",
            "sNext": "Siguiente",
            "sPrevious": "Anterior"
        },
        "oAria": {
            "sSortAscending": ": Activar para ordenar la columna de manera ascendente",
            "sSortDescending": ": Activar para ordenar la columna de manera descendente"
        }
    },

    // Get default configuration
    getDefaultConfig: function() {
        return {
            language: this.spanish,
            responsive: true,
            pageLength: 25,
            lengthMenu: [[10, 25, 50, 100, -1], [10, 25, 50, 100, "Todos"]],
            order: [[0, 'desc']],
            dom: '<"row"<"col-sm-12 col-md-6"l><"col-sm-12 col-md-6"f>>' +
                '<"row"<"col-sm-12"tr>>' +
                '<"row"<"col-sm-12 col-md-5"i><"col-sm-12 col-md-7"p>>',
            drawCallback: function() {
                // Initialize tooltips after table draw
                $('[data-bs-toggle="tooltip"]').tooltip();
            }
        };
    }
};

// PDF Export Helper
const PDFExport = {
    // Export table to PDF
    exportTableToPDF: function(tableId, filename = 'tabla.pdf') {
        // This is a placeholder - you would need to implement with jsPDF
        // For now, we'll use window.print() as fallback
        Utils.showInfo('Función de exportación PDF en desarrollo. Usando impresión del navegador...');
        window.print();
    },

    // Print specific element
    printElement: function(elementId) {
        const element = document.getElementById(elementId);
        if (!element) {
            Utils.showError('Elemento no encontrado para imprimir');
            return;
        }

        const printWindow = window.open('', '_blank');
        printWindow.document.write(`
            <html>
                <head>
                    <title>Imprimir</title>
                    <link href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap/5.3.0/css/bootstrap.min.css" rel="stylesheet">
                    <style>
                        body { padding: 20px; }
                        @media print {
                            .no-print { display: none !important; }
                        }
                    </style>
                </head>
                <body>
                    ${element.outerHTML}
                    <script>
                        window.onload = function() {
                            window.print();
                            window.close();
                        };
                    </script>
                </body>
            </html>
        `);
        printWindow.document.close();
    }
};

// Initialize application when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    // Initialize tooltips
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Initialize popovers
    const popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });

    // Auto-hide alerts
    setTimeout(function() {
        const alerts = document.querySelectorAll('.alert-dismissible');
        alerts.forEach(function(alert) {
            const alertInstance = bootstrap.Alert.getOrCreateInstance(alert);
            if (alertInstance) {
                alertInstance.close();
            }
        });
    }, 5000);

    // Add loading states to buttons with data-loading attribute
    document.querySelectorAll('[data-loading]').forEach(button => {
        button.addEventListener('click', function() {
            Utils.showLoading(this);
        });
    });

    // Form validation on submit
    document.querySelectorAll('form[data-validate]').forEach(form => {
        form.addEventListener('submit', function(e) {
            const validation = FormValidator.validateForm(this);
            if (!validation.isValid) {
                e.preventDefault();
                Utils.showError('Por favor, corrija los errores en el formulario');
            }
        });
    });

    // Initialize DataTables with Spanish language
    if (typeof $.fn.dataTable !== 'undefined') {
        $('.data-table').each(function() {
            if (!$.fn.DataTable.isDataTable(this)) {
                $(this).DataTable(DataTableConfig.getDefaultConfig());
            }
        });
    }

    // Debug log
    if (AppConfig.debug) {
        console.log('Sistema de Inventario JS initialized', AppConfig);
    }
});

// Export to global scope
window.App = {
    Config: AppConfig,
    Utils: Utils,
    FormValidator: FormValidator,
    DataTableConfig: DataTableConfig,
    PDFExport: PDFExport
};