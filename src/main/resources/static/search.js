// 아이콘: Lucide (ISC License)
const KINDS = [
  { name: '초등학교', short: '초등', icon: 'M4 10a4 4 0 0 1 4-4h8a4 4 0 0 1 4 4v10a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2zM8 10h8M8 18h8M8 22v-6a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v6M9 6V4a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2' },
  { name: '중학교', short: '중등', icon: 'M14 21v-3a2 2 0 0 0-4 0v3M18 4.933V21M4 6l7.106-3.79a2 2 0 0 1 1.788 0L20 6M6 11l-3.52 2.147a1 1 0 0 0-.48.854V19a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-5a1 1 0 0 0-.48-.853L18 11M6 4.933V21M14 9a2 2 0 1 1-4 0 2 2 0 0 1 4 0z' },
  { name: '고등학교', short: '고등', icon: 'M21.42 10.922a1 1 0 0 0-.019-1.838L12.83 5.18a2 2 0 0 0-1.66 0L2.6 9.08a1 1 0 0 0 0 1.832l8.57 3.908a2 2 0 0 0 1.66 0zM22 10v6M6 12.5V16a6 3 0 0 0 12 0v-3.5' },
  { name: '특수학교', short: '특수', icon: 'M11 14h2a2 2 0 0 0 0-4h-3c-.6 0-1.1.2-1.4.6L3 16M14.45 13.39l5.05-4.694C20.196 8 21 6.85 21 5.75a2.75 2.75 0 0 0-4.797-1.837.276.276 0 0 1-.406 0A2.75 2.75 0 0 0 11 5.75c0 1.2.802 2.248 1.5 2.946L16 11.95M2 15l6 6M7 20l1.6-1.4c.3-.4.8-.6 1.4-.6h4c1.1 0 2.1-.4 2.8-1.2l4.6-4.4a1 1 0 0 0-2.75-2.91' }
];
// 외국인학교, 각종학교처럼 위 네 종류가 아닌 학교
const OTHER_ICON = 'M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18zM6 12H4a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h2M18 9h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-2M10 6h4M10 10h4M10 14h4M10 18h4';

const EMPTY_TEXT = '맞는 학교가 없어요. 이름을 조금 짧게 입력해 보세요.';
const ERROR_TEXT = '학교를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.';
const BAR_HEIGHT = 68;
const ROW_HEIGHT = 66;
const LIST_PADDING = 16;
const LIST_MAX_HEIGHT = 428;
const TYPING_DELAY = 150;

const $ = (id) => document.getElementById(id);
const root = $('search');
const panel = $('panel');
const input = $('school-q');
const clearButton = $('clear');
const list = $('list');
const rows = $('rows');
const glide = $('glide');
const message = $('message');
const dots = $('dots');

let schools = [];
let selected = 0;
let settled = false; // 화면의 결과가 현재 검색어의 결과인지
let hover = false;
let focused = false;
let timer;
let request;

async function fetchSchools(keyword, signal) {
  const words = keyword.replace(/[^\p{L}\p{N}]+/gu, ' ').trim().split(' ');
  // 풀텍스트 인덱스(ngram)는 두 글자부터 찾을 수 있어서, 한 글자는 LIKE 검색을 쓴다
  const searchable = words.some((word) => word.length >= 2);
  const url = searchable ? '/api/search/full-text' : '/api/search/like';
  const params = new URLSearchParams({ keyword: searchable ? keyword : words.join(' ') });

  const response = await fetch(`${url}?${params}`, { signal });
  if (!response.ok) throw new Error(`검색 실패: ${response.status}`);
  return response.json();
}

function setQuery(text, delay = 0) {
  input.value = text;
  onQueryChange(delay);
}

function onQueryChange(delay) {
  clearTimeout(timer);
  request?.abort();
  settled = false;
  select(0);
  renderBar();

  const keyword = input.value.trim();
  if (!keyword) {
    showResult([], '');
    return;
  }
  timer = setTimeout(() => load(keyword), delay);
}

async function load(keyword) {
  const current = new AbortController();
  request = current;
  let found = [];
  let text = '';
  try {
    found = await fetchSchools(keyword, current.signal);
    if (!found.length) text = EMPTY_TEXT;
  } catch (error) {
    if (!current.signal.aborted) console.error(error);
    text = ERROR_TEXT;
  }
  if (current.signal.aborted) return; // 그 사이 검색어가 바뀜
  settled = true;
  showResult(found, text);
}

function showResult(found, text) {
  schools = found;
  rows.replaceChildren(...found.map(createRow));
  list.hidden = !found.length;
  list.scrollTop = 0;
  message.textContent = text;

  const listHeight = Math.min(found.length * ROW_HEIGHT + LIST_PADDING, LIST_MAX_HEIGHT);
  list.style.height = `${listHeight}px`;
  const messageHeight = text ? message.offsetHeight + 44 : 0;
  panel.style.height = `${BAR_HEIGHT + (found.length ? listHeight : messageHeight)}px`;
  select(0);
}

function createRow(school, index) {
  const row = $('row-template').content.firstElementChild.cloneNode(true);
  const icon = KINDS.find((kind) => kind.name === school.kind)?.icon ?? OTHER_ICON;
  row.querySelector('path').setAttribute('d', icon);
  row.querySelector('.row-name').textContent = school.name;
  row.querySelector('.row-address').textContent = school.address ?? '';
  // mouseenter와 달리 키보드로 스크롤될 때는 선택이 바뀌지 않는다
  row.addEventListener('mousemove', () => select(index));
  row.addEventListener('focus', () => select(index));
  row.addEventListener('mousedown', (e) => e.preventDefault());
  row.addEventListener('click', () => pick(school.name));
  return row;
}

function pick(text) {
  setQuery(text);
  input.focus();
}

function select(index) {
  selected = index;
  glide.style.transform = `translateY(${index * ROW_HEIGHT}px)`;
  [...rows.children].forEach((row, i) => row.classList.toggle('on', i === index));
}

function move(step) {
  if (!schools.length) return;
  select((selected + step + schools.length) % schools.length);
  const top = selected * ROW_HEIGHT;
  const bottom = top + ROW_HEIGHT + LIST_PADDING;
  if (top < list.scrollTop) list.scrollTop = top;
  else if (bottom > list.scrollTop + list.clientHeight) list.scrollTop = bottom - list.clientHeight;
}

function renderBar() {
  const hasText = input.value.trim() !== '';
  const open = !hasText && (hover || focused);
  panel.classList.toggle('has-text', hasText);
  clearButton.hidden = !hasText;
  dots.classList.toggle('open', open);
  dots.setAttribute('aria-hidden', String(!open));
  dots.querySelectorAll('button').forEach((button) => { button.tabIndex = open ? 0 : -1; });
  input.placeholder = !open ? '학교 이름이나 지역을 입력하세요' : window.innerWidth < 560 ? '검색' : '학교 검색';
}

KINDS.forEach((kind, index) => {
  const item = $('dot-template').content.firstElementChild.cloneNode(true);
  const button = item.querySelector('button');
  item.style.setProperty('--n', index + 1);
  item.querySelector('path').setAttribute('d', kind.icon);
  item.querySelector('.dot-label').textContent = kind.short;
  button.setAttribute('aria-label', kind.name);
  button.addEventListener('mousedown', (e) => e.preventDefault());
  button.addEventListener('click', () => pick(kind.name));
  dots.append(item);
});

root.addEventListener('mouseenter', () => { hover = true; renderBar(); });
root.addEventListener('mouseleave', () => { hover = false; renderBar(); });
root.addEventListener('focusin', () => { focused = true; renderBar(); });
root.addEventListener('focusout', (e) => {
  if (root.contains(e.relatedTarget)) return;
  focused = false;
  renderBar();
});

input.addEventListener('input', () => onQueryChange(TYPING_DELAY));
input.addEventListener('keydown', (e) => {
  if (e.isComposing) return; // 한글 조합 중
  if (e.key === 'ArrowDown') { e.preventDefault(); move(1); }
  if (e.key === 'ArrowUp') { e.preventDefault(); move(-1); }
  if (e.key === 'Enter' && settled && schools[selected]) pick(schools[selected].name);
  if (e.key === 'Escape') setQuery('');
});
clearButton.addEventListener('click', () => pick(''));

renderBar();
