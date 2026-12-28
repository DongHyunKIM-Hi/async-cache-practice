import http from 'k6/http';
import { sleep } from 'k6';

// 가상 사용자 10명이 10초 동안 강좌 상세를 되풀이해 봅니다.
export const options = { vus: 10, duration: '10s' };

export default function () {
  http.get('http://host.docker.internal:8080/api/courses/1');
  sleep(0.1);
}
