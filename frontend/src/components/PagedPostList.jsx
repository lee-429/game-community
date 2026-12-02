import { useResource } from '../hooks/useResource.js';
import { go, pageNumber } from '../routes/navigation.js';
import { State } from './Feedback.jsx';
import PostList from './PostList.jsx';
import Pagination from './Pagination.jsx';

export default function PagedPostList({ path, endpoint, query, empty, rank = false }) {
  const page = pageNumber(query);
  const posts = useResource(endpoint + '?page=' + page);
  return (
    <State resource={posts}>
      {(data) => (
        <>
          <PostList rows={data.items} empty={empty} rank={rank} offset={page * 10} />
          <Pagination
            page={page}
            pages={data.totalPages}
            navigate={(n) => go(path + '?page=' + n)}
          />
        </>
      )}
    </State>
  );
}
