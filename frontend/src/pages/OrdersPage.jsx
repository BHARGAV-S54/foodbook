import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  Container,
  Typography,
  Box,
  Paper,
  Chip,
  CircularProgress,
  Tabs,
  Tab,
} from '@mui/material';
import { orderAPI } from '../api/endpoints';
import { formatCurrency, formatDateTime, getStatusColor, getStatusLabel } from '../utils/helpers';

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState(0);

  useEffect(() => {
    fetchOrders();
  }, []);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const response = await orderAPI.getAllOrders();
      setOrders(response.data.data || []);
    } catch (error) {
      console.error('Error fetching orders:', error);
    } finally {
      setLoading(false);
    }
  };

  const activeOrders = orders.filter(o => !['DELIVERED', 'CANCELLED'].includes(o.status));
  const pastOrders = orders.filter(o => ['DELIVERED', 'CANCELLED'].includes(o.status));

  const displayedOrders = tab === 0 ? activeOrders : pastOrders;

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Container maxWidth="md" sx={{ py: 4 }}>
      <Typography variant="h4" fontWeight={600} gutterBottom>
        My Orders
      </Typography>

      <Tabs value={tab} onChange={(e, v) => setTab(v)} sx={{ mb: 3 }}>
        <Tab label={`Active (${activeOrders.length})`} />
        <Tab label={`Past (${pastOrders.length})`} />
      </Tabs>

      {displayedOrders.length === 0 ? (
        <Box sx={{ textAlign: 'center', py: 8 }}>
          <Typography variant="h6" color="text.secondary">
            No {tab === 0 ? 'active' : 'past'} orders
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
            {tab === 0 ? 'You have no ongoing orders' : 'Your completed orders will appear here'}
          </Typography>
        </Box>
      ) : (
        displayedOrders.map((order) => (
          <Paper
            key={order.id}
            component={Link}
            to={`/orders/${order.id}`}
            sx={{
              p: 3,
              mb: 2,
              textDecoration: 'none',
              display: 'block',
              '&:hover': { boxShadow: 4 },
            }}
          >
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
              <Box>
                <Typography variant="h6" fontWeight={600}>
                  {order.restaurant?.name || 'Restaurant'}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Order #{order.orderNumber}
                </Typography>
                <Typography variant="caption" color="text.secondary">
                  {formatDateTime(order.placedAt)}
                </Typography>
              </Box>
              <Chip
                label={getStatusLabel(order.status)}
                color={getStatusColor(order.status)}
                size="small"
              />
            </Box>

            <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap', mb: 2 }}>
              {order.items?.slice(0, 3).map((item, idx) => (
                <Chip
                  key={idx}
                  label={`${item.itemName} x${item.quantity}`}
                  size="small"
                  variant="outlined"
                />
              ))}
              {order.items?.length > 3 && (
                <Chip
                  label={`+${order.items.length - 3} more`}
                  size="small"
                  variant="outlined"
                />
              )}
            </Box>

            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Typography variant="body1" fontWeight={600} color="primary.main">
                {formatCurrency(order.total)}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {order.items?.length || 0} items
              </Typography>
            </Box>
          </Paper>
        ))
      )}
    </Container>
  );
}
