/**
 * Оболочка игрока QSP для QSP Editor.
 * Движок: @qsp/wasm-engine (официальный C-движок QSP в WASM).
 * Конвертер текста: @qsp/converters (qsps -> бинарный qsp).
 */
import { initQspEngine } from './wasm-engine.modern.js';
import { readQsps, writeQsp } from './converters.js';

const $ = (id) => document.getElementById(id);

let api = null;
let pendingSource = null;
let bootError = null;
let timerId = null;
let toastTimer = null;

// ---------------------------------------------------------------- utils

function sanitize(html) {
  if (html == null) return '';
  let s = String(html);
  s = s.replace(/<\s*(script|style|iframe|object|embed)[^>]*>[\s\S]*?<\s*\/\s*\1\s*>/gi, '');
  s = s.replace(/<\s*(script|style|iframe|object|embed)[^>]*\/?\s*>/gi, '');
  s = s.replace(/\son\w+\s*=\s*"[^"]*"/gi, '');
  s = s.replace(/\son\w+\s*=\s*'[^']*'/gi, '');
  s = s.replace(/\son\w+\s*=\s*[^\s>'"]+/gi, '');
  s = s.replace(/(href|src)\s*=\s*("|')?\s*javascript:[^"'>\s]*/gi, '$1="#"');
  return s;
}

function renderMain(text) {
  const el = $('main');
  el.innerHTML = sanitize(text).replace(/\r?\n/g, '<br>');
  el.scrollTop = el.scrollHeight;
}

function showError(msg) {
  const bar = $('errorBar');
  bar.textContent = msg;
  bar.style.display = 'block';
}
function hideError() { $('errorBar').style.display = 'none'; }

function toast(msg) {
  const t = $('toast');
  t.textContent = msg;
  t.style.display = 'block';
  if (toastTimer) clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { t.style.display = 'none'; }, 2600);
}

// ------------------------------------------------------------ dialogs

function showDialog(text, withInput, cb) {
  $('dlgText').innerHTML = sanitize(text).replace(/\r?\n/g, '<br>');
  const input = $('dlgInput');
  input.classList.toggle('hidden', !withInput);
  if (withInput) { input.value = ''; setTimeout(() => input.focus(), 50); }
  $('dlgMenu').classList.add('hidden');
  $('dlgMenu').innerHTML = '';
  $('dlgOk').classList.remove('hidden');
  $('overlay').style.display = 'flex';
  $('dlgOk').onclick = () => {
    $('overlay').style.display = 'none';
    cb(withInput ? input.value : undefined);
  };
}

function showMenu(items, cb) {
  const menu = $('dlgMenu');
  $('dlgText').textContent = '';
  $('dlgInput').classList.add('hidden');
  $('dlgOk').classList.add('hidden');
  menu.innerHTML = '';
  menu.classList.remove('hidden');
  items.forEach((item, index) => {
    const b = document.createElement('button');
    b.className = 'act';
    b.innerHTML = sanitize(item.name);
    b.onclick = () => {
      $('overlay').style.display = 'none';
      $('dlgOk').classList.remove('hidden');
      cb(index);
    };
    menu.appendChild(b);
  });
  $('overlay').style.display = 'flex';
}

// ------------------------------------------------------------- engine

function wireEngine(engine) {
  engine.on('main_changed', (text) => renderMain(text));
  let lastStats = '';
  let varsShown = true;
  const applyStats = () => {
    const el = $('stats');
    const s = sanitize(lastStats);
    el.innerHTML = s.replace(/\r?\n/g, '<br>');
    el.style.display = varsShown && s.trim() ? 'block' : 'none';
  };
  engine.on('stats_changed', (text) => { lastStats = text; applyStats(); });
  engine.on('actions_changed', (actions) => {
    const box = $('acts');
    box.innerHTML = '';
    actions.forEach((a, i) => {
      const b = document.createElement('button');
      b.className = 'act';
      b.innerHTML = sanitize(a.name);
      b.addEventListener('click', async () => {
        try {
          await engine.selectAction(i);
          await engine.execSelectedAction();
        } catch (e) {
          showError('Ошибка действия: ' + (e && e.message ? e.message : e));
        }
      });
      box.appendChild(b);
    });
  });
  engine.on('objects_changed', (objects) => {
    const box = $('objs');
    box.innerHTML = '';
    objects.forEach((o, i) => {
      const b = document.createElement('button');
      b.className = 'obj';
      b.innerHTML = sanitize(o.title || o.name);
      b.addEventListener('click', () => {
        try { engine.selectObject(i); } catch (e) { /* ignore */ }
      });
      box.appendChild(b);
    });
  });
  engine.on('panel_visibility', (type, shown) => {
    // QspPanel: MAIN=1, VARS=2, ACTS=4, OBJS=8, INPUT=16, VIEW=32
    if (type & 1) $('mainWrap').classList.toggle('hidden', !shown);
    if (type & 2) { varsShown = shown; applyStats(); }
    if (type & 4) $('actsWrap').classList.toggle('hidden', !shown);
    if (type & 8) $('objsWrap').classList.toggle('hidden', !shown);
    if (type & 16) $('inputWrap').classList.toggle('hidden', !shown);
  });
  engine.on('user_input', (text) => { $('inputField').value = text; });
  engine.on('msg', (text, closed) => showDialog(text, false, closed));
  engine.on('input', (text, onInput) => showDialog(text, true, onInput));
  engine.on('menu', (items, select) => showMenu(items, select));
  engine.on('wait', (ms, onComplete) => setTimeout(onComplete, Math.max(0, ms || 0)));
  engine.on('timer', (ms) => {
    if (timerId) { clearInterval(timerId); timerId = null; }
    if (ms > 0) {
      timerId = setInterval(() => {
        const p = engine.execCounter();
        if (p && p.catch) p.catch(() => {});
      }, ms);
    }
  });
  engine.on('version', (type, onVersion) => {
    onVersion(type === 'player' ? 'QSP Editor' : 'Android');
  });
  engine.on('error', (err) => {
    const line = err && err.line != null ? ' (строка ' + err.line + ')' : '';
    showError('Ошибка QSP' + line + ': ' + ((err && err.description) || 'неизвестная'));
  });
  engine.on('view', () => { /* картинки из игры в v1 не показываем */ });
  engine.on('init_game', () => { hideError(); });

  // Недоступные в v1 возможности — сообщаем и не блокируем движок
  engine.on('play_file', (path, volume, onReady) => { toast('Звук недоступен: ' + path); onReady(); });
  engine.on('close_file', (path, onReady) => onReady());
  engine.on('is_play', (path, onResult) => onResult(false));
  engine.on('save_game', (path, onSaved) => { toast('Сохранение пока недоступно'); onSaved(); });
  engine.on('load_save', (path, onLoaded) => { toast('Загрузка пока недоступна'); onLoaded(); });
  engine.on('open_game', (path, onOpened) => { toast('Внешние игры недоступны'); onOpened(); });
  engine.on('include_game', (path, onIncluded) => { toast('Библиотеки недоступны'); onIncluded(); });
  engine.on('remove_game', (path, onRemoved) => onRemoved());
  engine.on('system_cmd', (cmd) => { toast('EXEC: ' + cmd); });
}

// ---------------------------------------------------------- game load

async function runGame(text) {
  try {
    const locations = readQsps(text);
    if (!locations.length) {
      showError('Не найдено ни одной локации. Локация начинается со строки «# имя».');
      return;
    }
    const binary = writeQsp(locations);
    hideError();
    await api.openGame(binary);
    // openGame только загружает мир; старт игры — restartGame
    await api.restartGame();
  } catch (e) {
    showError('Ошибка запуска: ' + (e && e.message ? e.message : e));
  }
}

window.startGame = (text) => {
  if (bootError) {
    showError('Движок не запустился: ' + bootError);
    return;
  }
  if (!api) { pendingSource = text; return; }
  runGame(text);
};

async function boot() {
  try {
    const resp = await fetch('./qsp-engine.wasm');
    if (!resp.ok) throw new Error('HTTP ' + resp.status);
    const wasm = await resp.arrayBuffer();
    api = await initQspEngine(wasm);
    wireEngine(api);
    if (pendingSource !== null) {
      const src = pendingSource;
      pendingSource = null;
      await runGame(src);
    }
  } catch (e) {
    bootError = e;
    showError('Не удалось загрузить движок: ' + (e && e.message ? e.message : e));
  }
}

// Панель ввода (SHOWINPUT)
$('inputOk').addEventListener('click', () => {
  if (api) api.updateUserInput($('inputField').value);
});
$('inputField').addEventListener('keydown', (ev) => {
  if (ev.key === 'Enter' && api) api.updateUserInput($('inputField').value);
});

boot();
