let accessToken = null;

export const tokenStore = {
  getToken: () => accessToken,
  setToken: (token) => {
    accessToken = token || null;
  },
  clear: () => {
    accessToken = null;
  },
};
