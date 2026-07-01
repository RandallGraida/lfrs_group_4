import { spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import path from 'node:path';
import process from 'node:process';

const webDir = fileURLToPath(new URL('..', import.meta.url));
const rootDir = path.resolve(webDir, '..');

const children = [];
let shuttingDown = false;

function spawnProcess(command, args, cwd, label) {
  const child = spawn(command, args, {
    cwd,
    stdio: 'inherit',
    shell: process.platform === 'win32',
    env: process.env,
  });

  child.on('exit', (code, signal) => {
    if (shuttingDown) {
      return;
    }

    if (code !== null || signal) {
      console.error(`[${label}] exited with code ${code}`);
      shutdown(code === 0 ? 1 : code ?? 1);
    }
  });

  children.push(child);
  return child;
}

function runOnce(command, args, cwd, label) {
  return new Promise((resolve, reject) => {
    const child = spawn(command, args, {
      cwd,
      stdio: 'inherit',
      shell: process.platform === 'win32',
      env: process.env,
    });

    child.on('exit', (code) => {
      if (code === 0) {
        resolve();
        return;
      }

      reject(new Error(`[${label}] exited with code ${code}`));
    });

    child.on('error', reject);
  });
}

function shutdown(code = 0) {
  if (shuttingDown) {
    return;
  }

  shuttingDown = true;

  for (const child of children) {
    if (!child.killed) {
      child.kill('SIGTERM');
    }
  }

  setTimeout(() => {
    for (const child of children) {
      if (!child.killed) {
        child.kill('SIGKILL');
      }
    }
    process.exit(code);
  }, 5000).unref();
}

process.on('SIGINT', () => shutdown(130));
process.on('SIGTERM', () => shutdown(143));
process.on('exit', () => {
  shuttingDown = true;
  for (const child of children) {
    if (!child.killed) {
      child.kill('SIGTERM');
    }
  }
});

async function main() {
  spawnProcess('npm', ['run', 'start', '--', '--host', '127.0.0.1', '--port', '4200'], webDir, 'frontend');
  await runOnce('./mvnw', ['-q', '-DskipTests', 'package'], rootDir, 'package');
  spawnProcess('java', [
    '-DLFRS_SERVER_MODE=true',
    '-Djava.awt.headless=true',
    '-Dspring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db?date_class=TEXT&date_string_format=yyyy-MM-dd HH:mm:ss',
    '-Dspring.datasource.driver-class-name=org.sqlite.JDBC',
    '-Dspring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect',
    '-jar',
    'target/lfrs_group_4_oop-1.0-SNAPSHOT.jar'
  ], rootDir, 'backend');
}

main().catch((error) => {
  console.error(error);
  shutdown(1);
});
