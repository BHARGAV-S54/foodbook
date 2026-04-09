import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import {
  Container,
  Typography,
  Box,
  Paper,
  Button,
  Chip,
  CircularProgress,
  Divider,
  Stepper,
  Step,
  StepLabel,
  Grid,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
} from '@mui/material';
import { ArrowBack, Star } from '@mui/icons-material';
import { orderAPI, reviewAPI } from '../api/endpoints';
import { formatCurrency, formatDateTime, getStatusColor, getStatusLabel } from '../utils/helpers';

const orderSteps = ['Placed', 'Confirmed', 'Preparing', 'Out for Delivery', 'Delivered'];

export default function OrderDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showReviewDialog, setShowReviewDialog] = useState(false);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);

  useEffect(() => {
    fetchOrder();
  }, [id]);

  const fetchOrder = async () => {
    setLoading(true);
    try {
      const response = await orderAPI.getById(id);
      setOrder(response.data.data);
    } catch (error) {
      console.error('Error fetching order:', error);
      navigate('/orders');
    } finally {
      setLoading(false);
    }
  };

  const getStatusStep = (status) => {
    const steps = {
      PENDING: 0,
      CONFIRMED: 1,
      PREPARING: 2,
      OUT_FOR_DELIVERY: 3,
      DELIVERED: 4,
      CANCELLED: -1,
    };
    return steps[status] ?? -1;
  };

  const handleCancelOrder = async () => {
    if (!window.confirm('Are you sure you want to cancel this order?')) return;
    
    try {
      await orderAPI.cancel(id);
      fetchOrder();
    } catch (error) {
      alert(error.response?.data?.message || 'Failed to cancel order');
    }
  };

  const handleSubmitReview = async () => {
    setSubmittingReview(true);
    try {
      await reviewAPI.create(id, { rating, comment });
      setShowReviewDialog(false);
      fetchOrder();
    } catch (error) {
      alert(error.response?.data?.message || 'Failed to submit review');
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!order) {
    return (
      <Container sx={{ py: 8, textAlign: 'center' }}>
        <Typography variant="h5">Order not found</Typography>
      </Container>
    );
  }

  const statusStep = getStatusStep(order.status);
  const isActive = ['PENDING', 'CONFIRMED', 'PREPARING', 'OUT_FOR_DELIVERY'].includes(order.status);

  return (
    <Container maxWidth="md" sx={{ py: 4 }}>
      <Button
        startIcon={<ArrowBack />}
        onClick={() => navigate('/orders')}
        sx={{ mb: 2 }}
      >
        Back to Orders
      </Button>

      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 3 }}>
          <Box>
            <Typography variant="h5" fontWeight={600}>
              Order #{order.orderNumber}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Placed on {formatDateTime(order.placedAt)}
            </Typography>
          </Box>
          <Chip
            label={getStatusLabel(order.status)}
            color={getStatusColor(order.status)}
          />
        </Box>

        {order.status !== 'CANCELLED' && (
          <Stepper activeStep={statusStep} alternativeLabel sx={{ mb: 4 }}>
            {orderSteps.map((label) => (
              <Step key={label}>
                <StepLabel>{label}</StepLabel>
              </Step>
            ))}
          </Stepper>
        )}

        {order.status === 'CANCELLED' && (
          <Alert severity="error" sx={{ mb: 3 }}>
            This order was cancelled
            {order.cancellationReason && `: ${order.cancellationReason}`}
          </Alert>
        )}

        <Divider sx={{ my: 3 }} />

        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
          <Typography variant="h6" fontWeight={600}>
            {order.restaurant?.name}
          </Typography>
          <Button
            component={Link}
            to={`/restaurant/${order.restaurant?.id}`}
            size="small"
          >
            View Restaurant
          </Button>
        </Box>

        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          {order.restaurant?.address}
        </Typography>

        <Divider sx={{ my: 3 }} />

        <Typography variant="subtitle1" fontWeight={600} gutterBottom>
          Order Items
        </Typography>
        {order.items?.map((item) => (
          <Box key={item.id} sx={{ display: 'flex', justifyContent: 'space-between', py: 1 }}>
            <Box>
              <Typography>{item.itemName}</Typography>
              <Typography variant="body2" color="text.secondary">
                {item.quantity} x {formatCurrency(item.price)}
              </Typography>
            </Box>
            <Typography fontWeight={600}>{formatCurrency(item.itemTotal)}</Typography>
          </Box>
        ))}

        <Divider sx={{ my: 2 }} />

        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
          <Typography>Subtotal</Typography>
          <Typography>{formatCurrency(order.subtotal)}</Typography>
        </Box>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
          <Typography>Delivery Fee</Typography>
          <Typography>{formatCurrency(order.deliveryFee)}</Typography>
        </Box>
        {order.discount > 0 && (
          <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1, color: 'success.main' }}>
            <Typography>Discount</Typography>
            <Typography>-{formatCurrency(order.discount)}</Typography>
          </Box>
        )}
        <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 2 }}>
          <Typography variant="h6" fontWeight={600}>Total</Typography>
          <Typography variant="h6" fontWeight={600} color="primary.main">
            {formatCurrency(order.total)}
          </Typography>
        </Box>

        <Divider sx={{ my: 3 }} />

        <Typography variant="subtitle1" fontWeight={600} gutterBottom>
          Delivery Address
        </Typography>
        <Typography>
          {order.deliveryAddress?.label}
        </Typography>
        <Typography variant="body2" color="text.secondary">
          {order.deliveryAddress?.streetAddress}, {order.deliveryAddress?.city}, {order.deliveryAddress?.state} {order.deliveryAddress?.zipCode}
        </Typography>

        <Divider sx={{ my: 3 }} />

        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Typography variant="body2" color="text.secondary">
            Payment: {order.paymentMethod} - {order.paymentStatus}
          </Typography>
        </Box>

        {isActive && (
          <Box sx={{ mt: 3 }}>
            <Button
              variant="outlined"
              color="error"
              onClick={handleCancelOrder}
            >
              Cancel Order
            </Button>
          </Box>
        )}

        {order.status === 'DELIVERED' && (
          <Box sx={{ mt: 3 }}>
            <Button
              variant="contained"
              startIcon={<Star />}
              onClick={() => setShowReviewDialog(true)}
            >
              Rate Order
            </Button>
          </Box>
        )}
      </Paper>

      <Dialog open={showReviewDialog} onClose={() => setShowReviewDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Rate Your Order</DialogTitle>
        <DialogContent>
          <Box sx={{ display: 'flex', justifyContent: 'center', gap: 1, my: 2 }}>
            {[1, 2, 3, 4, 5].map((star) => (
              <IconButton key={star} onClick={() => setRating(star)}>
                <Star sx={{ fontSize: 40, color: star <= rating ? 'warning.main' : 'grey.300' }} />
              </IconButton>
            ))}
          </Box>
          <TextField
            fullWidth
            multiline
            rows={4}
            label="Your Review (optional)"
            value={comment}
            onChange={(e) => setComment(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setShowReviewDialog(false)}>Cancel</Button>
          <Button
            variant="contained"
            onClick={handleSubmitReview}
            disabled={submittingReview}
          >
            Submit Review
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
}
