@param org.example.ToDo todo

<form xmlns="https://hyperview.org/hyperview" id="${"todo" + todo.id()}">
    <text-field style="Input" name="updated_text_of_new_todo" value="${todo.text()}">
        <behavior trigger="submit" verb="post" href="${"/todos/" + todo.id() + "/edit"}"
                  action="replace" target="todoapp" />
    </text-field>
    <view style="Row">
        <text style="Action" verb="post" href="${"/todos/" + todo.id() + "/edit"}"
              action="replace" target="todoapp">Save</text>
        <text style="Action" href="${"/todos/" + todo.id()}"
              action="replace" target="${"todo" + todo.id()}">Cancel</text>
    </view>
</form>
