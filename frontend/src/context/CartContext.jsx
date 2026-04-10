import { createContext, useContext, useReducer, useCallback } from 'react';
import { cartAPI } from '../api/endpoints';

const CartContext = createContext(null);

const initialState = {
  cart: null,
  isLoading: false,
  error: null,
};

function cartReducer(state, action) {
  switch (action.type) {
    case 'SET_CART':
      return { ...state, cart: action.payload, isLoading: false, error: null };
    case 'SET_LOADING':
      return { ...state, isLoading: action.payload };
    case 'SET_ERROR':
      return { ...state, error: action.payload, isLoading: false };
    case 'CLEAR_CART':
      return { ...state, cart: null };
    default:
      return state;
  }
}

export function CartProvider({ children }) {
  const [state, dispatch] = useReducer(cartReducer, initialState);

  const fetchCart = useCallback(async () => {
    dispatch({ type: 'SET_LOADING', payload: true });
    try {
      const response = await cartAPI.getCart();
      dispatch({ type: 'SET_CART', payload: response.data.data });
    } catch (error) {
      dispatch({ type: 'SET_ERROR', payload: error.message });
    }
  }, []);

  const addToCart = async (menuItemId, quantity, specialInstructions = '') => {
    dispatch({ type: 'SET_LOADING', payload: true });
    try {
      const response = await cartAPI.addItem({ menuItemId, quantity, specialInstructions });
      dispatch({ type: 'SET_CART', payload: response.data.data });
      return true;
    } catch (error) {
      const message = error.response?.data?.message || error.message || 'Failed to add item to cart';
      dispatch({ type: 'SET_ERROR', payload: message });
      console.error('Add to cart error:', error.response?.data || error.message);
      return false;
    }
  };

  const updateCartItem = async (itemId, quantity, specialInstructions = '') => {
    dispatch({ type: 'SET_LOADING', payload: true });
    try {
      const response = await cartAPI.updateItem(itemId, { quantity, specialInstructions });
      dispatch({ type: 'SET_CART', payload: response.data.data });
      return true;
    } catch (error) {
      const message = error.response?.data?.message || error.message || 'Failed to update cart';
      dispatch({ type: 'SET_ERROR', payload: message });
      return false;
    }
  };

  const removeFromCart = async (itemId) => {
    dispatch({ type: 'SET_LOADING', payload: true });
    try {
      const response = await cartAPI.removeItem(itemId);
      dispatch({ type: 'SET_CART', payload: response.data.data });
      return true;
    } catch (error) {
      const message = error.response?.data?.message || error.message || 'Failed to remove item';
      dispatch({ type: 'SET_ERROR', payload: message });
      return false;
    }
  };

  const clearCart = async () => {
    dispatch({ type: 'SET_LOADING', payload: true });
    try {
      await cartAPI.clearCart();
      dispatch({ type: 'CLEAR_CART' });
      return true;
    } catch (error) {
      const message = error.response?.data?.message || error.message || 'Failed to clear cart';
      dispatch({ type: 'SET_ERROR', payload: message });
      return false;
    }
  };

  return (
    <CartContext.Provider
      value={{
        cart: state.cart,
        isLoading: state.isLoading,
        error: state.error,
        fetchCart,
        addToCart,
        updateCartItem,
        removeFromCart,
        clearCart,
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error('useCart must be used within a CartProvider');
  }
  return context;
}
