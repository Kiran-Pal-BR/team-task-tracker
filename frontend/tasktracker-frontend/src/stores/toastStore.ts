import { defineStore } from 'pinia';

export const useToastStore = defineStore('toast', {
  state: () => ({
    visible: false,
    message: '',
    color: 'success'
  }),
  actions: {
    show(message: string, color = 'success') {
      this.message = message;
      this.color = color;
      this.visible = true;
    },
    success(message: string) {
      this.show(message, 'success');
    },
    error(message: string) {
      this.show(message, 'error');
    }
  }
});
