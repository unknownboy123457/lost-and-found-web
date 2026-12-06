// Category management operations for Lost & Found System

const CategoryManager = {
  async getAll(onlyActive = false) {
    const res = await window.JavaApi.getCategories(onlyActive);
    const categories = (res.status === 'success' && Array.isArray(res.categories)) ? res.categories : [];
    return categories.sort((a, b) => a.name.localeCompare(b.name));
  },

  async getById(id) {
    const list = await this.getAll(false);
    return list.find(c => Number(c.id) === Number(id)) || null;
  },

  async save(data) {
    const res = await window.JavaApi.saveCategory(data);
    if (res.status === 'success' && res.category) {
      return { status: 'success', sid: res.category.id, msg: 'Category successfully saved.' };
    }
    return { status: 'failed', msg: res.msg || 'Failed to save category.' };
  },

  async delete(id) {
    await window.db.init();
    // Also handle cascade or warn if items belong to this category
    await window.db.delete('category_list', id);
    return { status: 'success', msg: 'Category successfully deleted.' };
  }
};

if (typeof window !== 'undefined') {
  window.CategoryManager = CategoryManager;
}

