import { categories } from '../utils/posts.js';

export default function CategoryTag({ category }) {
  return <span className={'tag tag-' + category}>{categories[category] || category}</span>;
}
