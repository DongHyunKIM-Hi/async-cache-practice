import http from 'k6/http';

// 가상 사용자 50명이 저마다 한 번씩, 한꺼번에 1번 강좌를 신청합니다. 정원은 30명입니다.
export const options = { vus: 50, iterations: 50 };

export default function () {
  http.post(
    'http://host.docker.internal:8080/api/courses/1/enrollments',
    JSON.stringify({ email: `user${__VU}@example.com` }),
    { headers: { 'Content-Type': 'application/json' } },
  );
}
