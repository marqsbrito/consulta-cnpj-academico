import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import test from 'node:test';

const root = new URL('../', import.meta.url);
const read = (path) => readFileSync(new URL(path, root), 'utf8');

test('estrutura e documentação apontam para arquivos existentes', () => {
  for (const path of ['README.md', 'AGENTS.md', 'docs/escopo.md', 'docs/ferramentas.md', 'docs/verificacao.md']) {
    const content = read(path);
    assert.match(content, /^# /);
    for (const [, target] of content.matchAll(/\[[^\]]+\]\(([^)]+)\)/g)) {
      if (!target.startsWith('https://')) {
        readFileSync(new URL(target, new URL(path, root)));
      }
    }
  }
});

for (const name of ['revisar-validacao-cnpj', 'revisar-consulta-cadastral', 'verification-before-completion']) {
  test('skill de repositório: ' + name, () => {
    const content = read('.agents/skills/' + name + '/SKILL.md').replaceAll('\r\n', '\n');
    const header = content.match(/^---\nname: ([a-z0-9-]+)\ndescription: (.+)\n---\n/);
    assert.ok(header, 'Cabeçalho de skill ausente ou inesperado');
    assert.equal(header[1], name);
    assert.ok(header[2].trim().length > 0);
    assert.match(content.slice(header[0].length), /# .+/);
  });
}

test('texto e licença do Superpowers coincidem com a revisão documentada', () => {
  const expected = {
    'SKILL.md': '7d45333cc4a49c57a80df6c1fe2fa777a207afbc',
    'LICENSE': 'abf0390320aa14406af7a520b9b0739fdda9bf08',
  };
  for (const [name, id] of Object.entries(expected)) {
    const bytes = readFileSync(new URL('.agents/skills/verification-before-completion/' + name, root));
    const actual = createHash('sha1').update('blob ' + bytes.length + '\0').update(bytes).digest('hex');
    assert.equal(actual, id, name);
  }
});

test('Git ignora configurações privadas e mantém as skills versionáveis', () => {
  const git = (...args) => execFileSync('git', args, { cwd: fileURLToPath(root), encoding: 'utf8' });
  const paths = ['.env', '.env.local', 'credencial-teste.pfx', 'dados-locais/exemplo.json'];
  const ignored = git('check-ignore', '--no-index', '--', ...paths, '.env.example', '.agents/skills/revisar-validacao-cnpj/SKILL.md');
  assert.deepEqual(ignored.trimEnd().split(/\r?\n/), paths);
});
