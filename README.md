# Spring Direct Field Auto-Grow Limit Reproducer

This project demonstrates that `DataBinder` applies its default `autoGrowCollectionLimit` of `256` for bean-property binding, but not for direct-field binding.

Run:

```sh
mvn test
```

Expected result for this reproducer:

All four tests describe the behavior that should be consistent across bean-property and direct-field binding:

- Index `255` should bind successfully in both modes because it is still within the default limit of `256`.
- Index `256` should be rejected in both modes because it is just outside that limit.

With current Spring behavior, the first three tests pass, but `directFieldAccessShouldHonorDefaultAutoGrowCollectionLimitToo` fails because direct-field binding accepts `items[256].name` instead of rejecting it like bean-property binding does.
