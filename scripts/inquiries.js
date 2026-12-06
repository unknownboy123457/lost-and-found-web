// Inquiries and Contact Messages manager for Lost & Found System

const InquiryManager = {
  async getAll() {
    const res = await window.JavaApi.getInquiries();
    const inquiries = (res.status === 'success' && Array.isArray(res.inquiries)) ? res.inquiries : [];
    return inquiries.sort((a, b) => {
      if (a.status !== b.status) {
        return a.status - b.status;
      }
      return new Date(b.created_at || 0) - new Date(a.created_at || 0);
    });
  },

  async getById(id) {
    const list = await this.getAll();
    return list.find(i => Number(i.id) === Number(id)) || null;
  },

  async save(data) {
    const isVisitor = data.visitor !== undefined;
    const res = await window.JavaApi.submitInquiry({
      fullname: data.fullname ? data.fullname.trim() : '',
      contact: data.contact ? data.contact.trim() : '',
      email: data.email ? data.email.trim() : '',
      message: data.message ? data.message.trim() : ''
    });
    if (res.status === 'success' && res.inquiry) {
      const msg = isVisitor
        ? "Your Message has been sent successfully. We will reach out using your contact information as soon as we see your message. Thank you!"
        : "New Inquiry successfully saved.";
      return { status: 'success', id: res.inquiry.id, msg };
    }
    return { status: 'failed', msg: res.msg || 'Failed to submit inquiry.' };
  },

  async delete(id) {
    await window.db.init();
    await window.db.delete('inquiry_list', id);
    return { status: 'success', msg: 'Inquiry successfully deleted.' };
  },

  async getUnreadCount() {
    await window.db.init();
    const list = await window.db.getAll('inquiry_list');
    return list.filter(i => Number(i.status) === 0).length;
  }
};

if (typeof window !== 'undefined') {
  window.InquiryManager = InquiryManager;
}

