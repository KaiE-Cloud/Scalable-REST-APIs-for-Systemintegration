class Dynamic:
    pass

d = Dynamic()
for i in range(3):
    setattr(d, f"attr{i}", i * 10)

print(d.attr0)  # Output: 20
print(d.attr1)
print(d.attr2)
#print(d.attr3)  # returns error