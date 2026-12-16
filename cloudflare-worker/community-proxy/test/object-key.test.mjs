import assert from "node:assert/strict";
import test from "node:test";
import worker from "../src/index.ts";

test("legacy translation keys preserve spaces and reject traversal", async () => {
  const env = { TRANSLATIONS_BUCKET: { get: async key => ({ body: key }) } };
  const get = key => worker.fetch(
    new Request("https://example.org/v1/translations/object/" + key), env
  );
  const response = await get("book/fa/engine%20name.bin");
  assert.equal(response.status, 200);
  assert.equal(await response.text(), "book/fa/engine name.bin");
  assert.equal((await get("book%2F..%2Fprivate")).status, 400);
});
