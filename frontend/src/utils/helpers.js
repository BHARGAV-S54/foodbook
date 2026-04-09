export const formatCurrency = (amount) => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(amount);
};

export const formatDate = (dateString) => {
  const options = { year: 'numeric', month: 'short', day: 'numeric' };
  return new Date(dateString).toLocaleDateString('en-US', options);
};

export const formatDateTime = (dateString) => {
  const options = { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' };
  return new Date(dateString).toLocaleString('en-US', options);
};

export const getStatusColor = (status) => {
  const colors = {
    PENDING: 'warning',
    CONFIRMED: 'info',
    PREPARING: 'primary',
    OUT_FOR_DELIVERY: 'secondary',
    DELIVERED: 'success',
    CANCELLED: 'error',
  };
  return colors[status] || 'default';
};

export const getStatusLabel = (status) => {
  const labels = {
    PENDING: 'Pending',
    CONFIRMED: 'Confirmed',
    PREPARING: 'Preparing',
    OUT_FOR_DELIVERY: 'Out for Delivery',
    DELIVERED: 'Delivered',
    CANCELLED: 'Cancelled',
  };
  return labels[status] || status;
};

export const getPriceRangeLabel = (range) => {
  const labels = {
    BUDGET: '$',
    MODERATE: '$$',
    EXPENSIVE: '$$$',
  };
  return labels[range] || range;
};
